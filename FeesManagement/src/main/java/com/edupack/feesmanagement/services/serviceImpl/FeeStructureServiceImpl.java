package com.edupack.feesmanagement.services.serviceImpl;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.feesmanagement.Models.Enums.FeeStructureStatus;
import com.edupack.feesmanagement.Models.Enums.StudentCategory;
import com.edupack.feesmanagement.Models.FeeStructure;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import com.edupack.feesmanagement.Repositories.FeeStructureItemRepository;
import com.edupack.feesmanagement.Repositories.FeeStructureRepository;
import com.edupack.feesmanagement.services.FeeStructureService;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.currency.context.Repository.SystemCurrencyRepository;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeeStructureServiceImpl extends DomainServiceImpl<FeeStructure, CreateFeeStructure, CreateFeeStructure>
        implements FeeStructureService {
    private final FeeStructureRepository feeStructureRepository;
    private final CurriculumProgramRepository curriculumProgramRepository;
    private final AdmissionAcademicYearRepository admissionAcademicYearRepository;
    private final SystemCurrencyRepository systemCurrencyRepository;
    private final FeeStructureItemRepository feeStructureItemRepository;

    public FeeStructureServiceImpl(FeeStructureRepository feeStructureRepository,
                                   CurriculumProgramRepository curriculumProgramRepository,
                                   AdmissionAcademicYearRepository admissionAcademicYearRepository,
                                   SystemCurrencyRepository systemCurrencyRepository,
                                   FeeStructureItemRepository feeStructureItemRepository) {
        super(feeStructureRepository);
        this.feeStructureRepository = feeStructureRepository;
        this.curriculumProgramRepository = curriculumProgramRepository;
        this.admissionAcademicYearRepository = admissionAcademicYearRepository;
        this.systemCurrencyRepository = systemCurrencyRepository;
        this.feeStructureItemRepository = feeStructureItemRepository;
    }

    @Override
    protected Class<FeeStructure> getEntityClass() {
        return FeeStructure.class;
    }

    @Override
    @Transactional
    public FeeStructure create(CreateFeeStructure command) {
        if (command == null) throw new InvalidRequestException("Fee structure payload is required");
        Resolved resolved = resolve(command);
        int nextVersion = nextVersion(resolved, null);
        FeeStructure structure = FeeStructure.fromCommand(command);
        structure.setProgram(resolved.program());
        structure.setAdmissionAcademicYear(resolved.academicYear());
        structure.setCurrency(resolved.currency());
        structure.setYearOfStudy(resolved.yearOfStudy());
        structure.setStudentCategory(resolved.category());
        structure.setStructureVersion(nextVersion);
        structure.setStatus(FeeStructureStatus.DRAFT);
        structure.setEffectiveFrom(command.getEffectiveFrom());
        structure.setEffectiveTo(command.getEffectiveTo());
        structure.setName(resolveName(command.getName(), resolved, nextVersion));
        structure.setActive(true);
        structure.setDeleted(false);
        return feeStructureRepository.save(structure);
    }

    @Override
    @Transactional
    public FeeStructure update(CreateFeeStructure command) {
        if (command == null || command.getId() == null) throw new InvalidRequestException("Fee structure id is required");
        FeeStructure structure = findById(command.getId());
        ensureDraft(structure, "edited");
        Resolved resolved = resolve(command);
        Integer conflict = feeStructureRepository.findMaxVersion(resolved.program().getId(),
                resolved.academicYear().getId(), resolved.yearOfStudy(), resolved.category(), resolved.currency().getId());
        FeeStructure sameIdentity = null;
        if (conflict != null) {
            sameIdentity = feeStructureRepository.findIdentity(resolved.program().getId(), resolved.academicYear().getId(),
                    resolved.yearOfStudy(), resolved.category(), resolved.currency().getId(), structure.getStructureVersion()).orElse(null);
        }
        if (sameIdentity != null && !sameIdentity.getId().equals(structure.getId())) {
            throw new InvalidRequestException("A fee structure with the same programme, academic year, year of study, category, currency and version already exists");
        }
        structure.setProgram(resolved.program());
        structure.setAdmissionAcademicYear(resolved.academicYear());
        structure.setCurrency(resolved.currency());
        structure.update(command);
        structure.setYearOfStudy(resolved.yearOfStudy());
        structure.setStudentCategory(resolved.category());
        structure.setName(resolveName(command.getName(), resolved, structure.getStructureVersion()));
        structure.setEffectiveFrom(command.getEffectiveFrom());
        structure.setEffectiveTo(command.getEffectiveTo());
        return feeStructureRepository.save(structure);
    }

    @Override
    @Transactional
    public FeeStructure publish(Long id) {
        FeeStructure structure = findById(id);
        if (structure.getStatus() == FeeStructureStatus.ARCHIVED) {
            throw new InvalidRequestException("Archived fee structures cannot be published");
        }
        if (structure.getStatus() == FeeStructureStatus.ACTIVE) {
            throw new InvalidRequestException("Fee structure is already published");
        }
        List<FeeStructureItem> items = feeStructureItemRepository
                .findByFeeStructure_IdAndDeletedFalseOrderBySortOrderAscIdAsc(id);
        if (items.isEmpty()) {
            throw new InvalidRequestException("Add at least one fee item before publishing the fee structure");
        }
        for (FeeStructureItem item : items) {
            if (item.getAmount() == null || item.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidRequestException("All fee structure items must have a positive amount before publishing");
            }
        }
        validateDates(structure.getEffectiveFrom(), structure.getEffectiveTo());
        structure.setStatus(FeeStructureStatus.ACTIVE);
        structure.setActive(true);
        return feeStructureRepository.save(structure);
    }

    @Override
    @Transactional
    public FeeStructure archive(Long id) {
        FeeStructure structure = findById(id);
        if (structure.getStatus() == FeeStructureStatus.ARCHIVED) {
            throw new InvalidRequestException("Fee structure is already archived");
        }
        structure.setStatus(FeeStructureStatus.ARCHIVED);
        structure.setActive(false);
        return feeStructureRepository.save(structure);
    }

    @Override
    @Transactional
    public FeeStructure createNewVersion(Long id) {
        FeeStructure source = findById(id);
        int version = nextVersion(new Resolved(source.getProgram(), source.getAdmissionAcademicYear(), source.getCurrency(),
                source.getYearOfStudy(), source.getStudentCategory()), null);
        FeeStructure copy = cloneHeader(source, source.getAdmissionAcademicYear(), version);
        copy.setName(source.getName() + " v" + version);
        copy = feeStructureRepository.save(copy);
        copyItems(source, copy);
        return copy;
    }

    @Override
    @Transactional
    public FeeStructure duplicateToAcademicYear(Long id, Long academicYearId, String name) {
        FeeStructure source = findById(id);
        if (academicYearId == null) throw new InvalidRequestException("Target academic year is required");
        AdmissionAcademicYear targetYear = admissionAcademicYearRepository.findById(academicYearId)
                .filter(a -> !a.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Academic year not found: " + academicYearId));
        Resolved target = new Resolved(source.getProgram(), targetYear, source.getCurrency(),
                source.getYearOfStudy(), source.getStudentCategory());
        int version = nextVersion(target, null);
        FeeStructure copy = cloneHeader(source, target.academicYear(), version);
        copy.setName(resolveName(name, target, version));
        copy = feeStructureRepository.save(copy);
        copyItems(source, copy);
        return copy;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> detail(Long id) {
        FeeStructure structure = findById(id);
        List<FeeStructureItem> items = feeStructureItemRepository
                .findByFeeStructure_IdAndDeletedFalseOrderBySortOrderAscIdAsc(id);
        BigDecimal total = items.stream()
                .map(FeeStructureItem::getAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("structure", structure);
        result.put("items", items);
        result.put("total", total);
        return result;
    }

    @Override
    @Transactional
    public void delete(long id) {
        FeeStructure structure = findById(id);
        if (structure.getStatus() == FeeStructureStatus.ACTIVE) {
            throw new InvalidRequestException("Published fee structures are locked; archive instead of deleting");
        }
        List<FeeStructureItem> items = feeStructureItemRepository
                .findByFeeStructure_IdAndDeletedFalseOrderBySortOrderAscIdAsc(id);
        feeStructureItemRepository.deleteAll(items);
        super.delete(id);
    }

    @Override
    @Transactional
    public void pseudoDelete(long id) {
        FeeStructure structure = findById(id);
        if (structure.getStatus() == FeeStructureStatus.ACTIVE) {
            throw new InvalidRequestException("Published fee structures are locked; archive instead of deleting");
        }
        structure.setDeleted(true);
        structure.setActive(false);
        feeStructureRepository.save(structure);
    }

    private void ensureDraft(FeeStructure structure, String verb) {
        if (structure.getStatus() == FeeStructureStatus.ACTIVE) {
            throw new InvalidRequestException("Published fee structures are locked and cannot be " + verb
                    + ". Create a new version to make changes.");
        }
        if (structure.getStatus() == FeeStructureStatus.ARCHIVED) {
            throw new InvalidRequestException("Archived fee structures cannot be " + verb);
        }
    }

    private Resolved resolve(CreateFeeStructure command) {
        if (command.getProgram() == null) throw new InvalidRequestException("Programme is required");
        if (command.getAdmissionAcademicYear() == null) throw new InvalidRequestException("Academic year is required");
        CurriculumProgram program = curriculumProgramRepository.findById(command.getProgram())
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Programme not found: " + command.getProgram()));
        AdmissionAcademicYear year = admissionAcademicYearRepository.findById(command.getAdmissionAcademicYear())
                .filter(y -> !y.isDeleted())
                .orElseThrow(() -> new InvalidRequestException("Academic year not found: " + command.getAdmissionAcademicYear()));
        int yearOfStudy = command.getYearOfStudy() == null ? 1 : command.getYearOfStudy();
        if (yearOfStudy < 1) throw new InvalidRequestException("Year of study must be at least 1");
        Integer durationYears = parseDurationYears(program.getDuration());
        if (durationYears != null && yearOfStudy > durationYears) {
            throw new InvalidRequestException("Year of study " + yearOfStudy + " exceeds the programme duration ("
                    + durationYears + " years) for " + program.getName());
        }
        StudentCategory category = command.getStudentCategory() == null ? StudentCategory.LOCAL : command.getStudentCategory();
        SystemCurrency currency = resolveCurrency(command.getCurrency());
        validateDates(command.getEffectiveFrom(), command.getEffectiveTo());
        return new Resolved(program, year, currency, yearOfStudy, category);
    }

    private SystemCurrency resolveCurrency(Long currencyId) {
        if (currencyId != null) {
            return systemCurrencyRepository.findById(currencyId)
                    .filter(c -> !c.isDeleted())
                    .orElseThrow(() -> new InvalidRequestException("Currency not found: " + currencyId));
        }
        return systemCurrencyRepository.findByDefaultCurrencyTrue()
                .or(() -> systemCurrencyRepository.findByCode("USD"))
                .or(() -> systemCurrencyRepository.findByActiveIsTrue().stream().findFirst())
                .orElseThrow(() -> new InvalidRequestException("No currency is configured in Parameters"));
    }

    private void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new InvalidRequestException("Effective to date must be on or after effective from date");
        }
    }

    private Integer parseDurationYears(String duration) {
        if (duration == null || duration.isBlank()) return null;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)").matcher(duration);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : null;
    }

    private int nextVersion(Resolved resolved, Long excludeId) {
        Integer max = feeStructureRepository.findMaxVersion(resolved.program().getId(),
                resolved.academicYear().getId(), resolved.yearOfStudy(), resolved.category(), resolved.currency().getId());
        return max == null ? 1 : max + 1;
    }

    private String resolveName(String provided, Resolved resolved, int version) {
        if (provided != null && !provided.isBlank()) return provided.trim();
        String year = resolved.academicYear().getYear() == null ? ""
                : String.valueOf(resolved.academicYear().getYear().getYear());
        String suffix = version > 1 ? " v" + version : "";
        return resolved.program().getName() + " - Year " + resolved.yearOfStudy() + " Fees "
                + (year.isBlank() ? "" : year) + suffix;
    }

    private FeeStructure cloneHeader(FeeStructure source, AdmissionAcademicYear targetYear, int version) {
        FeeStructure copy = new FeeStructure();
        copy.setName(source.getName());
        copy.setProgram(source.getProgram());
        copy.setAdmissionAcademicYear(targetYear);
        copy.setCurrency(source.getCurrency());
        copy.setYearOfStudy(source.getYearOfStudy());
        copy.setStudentCategory(source.getStudentCategory());
        copy.setStructureVersion(version);
        copy.setStatus(FeeStructureStatus.DRAFT);
        copy.setEffectiveFrom(source.getEffectiveFrom());
        copy.setEffectiveTo(source.getEffectiveTo());
        copy.setActive(true);
        copy.setDeleted(false);
        return copy;
    }

    private void copyItems(FeeStructure source, FeeStructure target) {
        List<FeeStructureItem> copies = new ArrayList<>();
        for (FeeStructureItem item : feeStructureItemRepository
                .findByFeeStructure_IdAndDeletedFalseOrderBySortOrderAscIdAsc(source.getId())) {
            FeeStructureItem copy = new FeeStructureItem();
            copy.setFeeStructure(target);
            copy.setFeeItem(item.getFeeItem());
            copy.setAmount(item.getAmount());
            copy.setMandatory(item.getMandatory());
            copy.setBillingFrequency(item.getBillingFrequency());
            copy.setDueOffsetDays(item.getDueOffsetDays());
            copy.setSortOrder(item.getSortOrder());
            copy.setActive(true);
            copy.setDeleted(false);
            copies.add(copy);
        }
        feeStructureItemRepository.saveAll(copies);
    }

    private record Resolved(CurriculumProgram program, AdmissionAcademicYear academicYear, SystemCurrency currency,
                            Integer yearOfStudy, StudentCategory category) {}
}
