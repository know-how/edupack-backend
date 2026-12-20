package com.edupack.assetmanagement.services.serviceImpl;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetBookTransaction;
import com.edupack.assetmanagement.Model.AssetCategory;
import com.edupack.assetmanagement.Model.AssetClassification;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetGroup;
import com.edupack.assetmanagement.Model.AssetImpairment;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.Model.AssetTransfer;
import com.edupack.assetmanagement.Model.AssetType;
import com.edupack.assetmanagement.Repositories.AssetBookTransactionRepository;
import com.edupack.assetmanagement.Repositories.AssetCategoryRepository;
import com.edupack.assetmanagement.Repositories.AssetClassificationRepository;
import com.edupack.assetmanagement.Repositories.AssetDisposalRepository;
import com.edupack.assetmanagement.Repositories.AssetGroupRepository;
import com.edupack.assetmanagement.Repositories.AssetImpairmentRepository;
import com.edupack.assetmanagement.Repositories.AssetLocationRepository;
import com.edupack.assetmanagement.Repositories.AssetMaintenanceRepository;
import com.edupack.assetmanagement.Repositories.AssetRepository;
import com.edupack.assetmanagement.Repositories.AssetTransferRepository;
import com.edupack.assetmanagement.Repositories.AssetTypeRepository;
import com.edupack.assetmanagement.events.AssetDisposedEvent;
import com.edupack.assetmanagement.events.AssetTransferCompletedEvent;
import com.edupack.assetmanagement.services.AssetAccountingService;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.ApproveAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.CommissionAssetCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.ExecuteAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.ImpairAssetCommand;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
import com.edupack.assetmanagement.services.commands.RegisterFleetAssetCommand;
import com.edupack.assetmanagement.services.commands.RegisterPropertyAssetCommand;
import com.edupack.assetmanagement.services.commands.RejectAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.RunDepreciationCommand;
import com.edupack.assetmanagement.services.commands.UpdateAssetCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.financialcore.Model.CostCenter;
import com.edupack.financialcore.Repositories.CostCenterRepository;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetServiceImpl implements AssetService {

    public static final String STATUS_WORKING = "WORKING";
    public static final String STATUS_FAULT = "FAULT";
    public static final String STATUS_DISPOSED = "DISPOSED";

    public static final String TRANSFER_PENDING = "PENDING";
    public static final String TRANSFER_APPROVED = "APPROVED";
    public static final String TRANSFER_REJECTED = "REJECTED";
    public static final String TRANSFER_COMPLETED = "COMPLETED";
    public static final String TRANSFER_CANCELLED = "CANCELLED";

    public static final String METHOD_STRAIGHT_LINE = "STRAIGHT_LINE";
    public static final String METHOD_NONE = "NONE";

    private static final String CONDITION_NON_FUNCTIONAL = "non-functional";
    private static final Set<String> VALID_STATUSES =
            Set.of(STATUS_WORKING, STATUS_FAULT, STATUS_DISPOSED);
    private static final Set<String> VALID_UPDATE_STATUSES =
            Set.of(STATUS_WORKING, STATUS_FAULT);
    private static final Set<String> VALID_DEPRECIATION_METHODS =
            Set.of(METHOD_STRAIGHT_LINE, METHOD_NONE);

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
    private static final BigDecimal MONTH_EPSILON = new BigDecimal("0.01");

    private final AssetRepository assetRepository;
    private final AssetClassificationRepository classificationRepository;
    private final AssetCategoryRepository categoryRepository;
    private final AssetTypeRepository typeRepository;
    private final AssetGroupRepository groupRepository;
    private final AssetLocationRepository locationRepository;
    private final AssetMaintenanceRepository maintenanceRepository;
    private final AssetDisposalRepository disposalRepository;
    private final AssetImpairmentRepository impairmentRepository;
    private final AssetTransferRepository transferRepository;
    private final AssetBookTransactionRepository bookTransactionRepository;
    private final AssetAccountingService accountingService;
    private final CampusRepository campusRepository;
    private final CostCenterRepository costCenterRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${edupack.asset.depreciation-cutoff-day:15}")
    private int depreciationCutoffDay = 15;

    // ---- Registration / acquisition -------------------------------------------

    @Override
    public Asset register(CreateAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset payload is required");
        }
        String assetName = requiredText(command.assetName(), "Asset name");
        AssetClassification classification = requireClassification(command.classificationId());
        AssetGroup group = requireGroup(command.groupId());
        validateHierarchy(group);

        AssetLocation location = null;
        if (command.locationId() != null) {
            location = requireLocation(command.locationId());
        } else if (command.campusId() == null) {
            throw new InvalidRequestException("Asset location is required");
        }
        Campus campus = resolveCampusNullable(command.campusId());
        if (campus == null && location != null && location.getCampus() != null) {
            campus = location.getCampus();
        }
        if (campus != null && location != null && location.getCampus() != null
                && !location.getCampus().getId().equals(campus.getId())) {
            throw new InvalidRequestException("Selected location does not belong to the selected campus");
        }
        CostCenter costCenter = resolveCostCenterNullable(command.costCenterId());

        return persistAsset(assetName, command.serialNumber(), classification, group, location,
                campus, costCenter, command.departmentId(), command.fundSource(), command.custodian(),
                command.condition(), command.manufacturer(), command.model(), command.value(),
                command.datePurchased(), command.notes(), command.usefulLifeMonths(),
                command.residualValue(), command.depreciationMethod(), command.depreciationStartDate(),
                command.inServiceDate(), command.capitalize(), command.budgetId(),
                command.creditAccountNumber(), command.fiscalYearId(), null, false);
    }

    @Override
    public Asset registerFromFleet(RegisterFleetAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Fleet asset payload is required");
        }
        String registration = requiredText(command.registrationNumber(), "Vehicle registration number").toUpperCase(Locale.ROOT);
        String make = requiredText(command.make(), "Vehicle make");
        String model = requiredText(command.model(), "Vehicle model");

        AssetClassification classification = ensureClassification("MV", "Motor Vehicles / Fleet");
        AssetCategory category = ensureCategory("FLEET", "Fleet & Vehicles");
        AssetType type = ensureType(category, "VEH", "Vehicles");
        AssetGroup group = ensureGroup(type, "VEH-GEN", "Fleet Vehicles");

        Campus campus = resolveCampusNullable(command.campusId());
        AssetLocation location;
        if (command.locationId() != null) {
            location = requireLocation(command.locationId());
            if (campus == null && location.getCampus() != null) {
                campus = location.getCampus();
            }
            if (campus != null && location.getCampus() != null
                    && !location.getCampus().getId().equals(campus.getId())) {
                throw new InvalidRequestException("Selected location does not belong to the selected campus");
            }
        } else {
            location = resolveFleetLocation(campus);
        }
        CostCenter costCenter = resolveCostCenterNullable(command.costCenterId());

        String assetName = make + " " + model + " (" + registration + ")";
        return persistAsset(assetName, registration, classification, group, location,
                campus, costCenter, command.departmentId(), command.fundSource(), command.custodian(),
                command.condition(), make, model, command.acquisitionCost(),
                command.acquisitionDate(), command.notes(), command.usefulLifeMonths(),
                command.residualValue(), command.depreciationMethod(), command.acquisitionDate(),
                command.acquisitionDate(), command.capitalize(), command.budgetId(),
                command.creditAccountNumber(), command.fiscalYearId(), null, false);
    }

    @Override
    public Asset registerFromProperty(RegisterPropertyAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Property asset payload is required");
        }
        String propertyType = StringUtils.hasText(command.propertyType())
                ? command.propertyType().trim().toUpperCase(Locale.ROOT) : "BUILDING";
        AssetClassification classification;
        AssetGroup group;
        Asset parent = command.parentAssetId() == null ? null : requireAsset(command.parentAssetId());
        if (parent != null) {
            if (STATUS_DISPOSED.equalsIgnoreCase(parent.getStatus())) {
                throw new InvalidRequestException("Cannot add a component to a disposed asset");
            }
            classification = parent.getClassification();
            group = parent.getGroup();
        } else {
            String[] definition = propertyClassification(propertyType);
            classification = ensureClassification(definition[0], definition[1]);
            AssetCategory category = ensureCategory("PROP", "Property, Land & Buildings");
            AssetType type = ensureType(category, "PROP", "Property");
            group = ensureGroup(type, "PROP-GEN", "Property & Infrastructure");
        }

        Campus campus = resolveCampusNullable(command.campusId());
        AssetLocation location = command.locationId() != null ? requireLocation(command.locationId()) : null;
        CostCenter costCenter = resolveCostCenterNullable(command.costCenterId());
        Long departmentId = command.departmentId();
        String fundSource = command.fundSource();
        if (parent != null) {
            if (campus == null) {
                campus = parent.getCampus();
            }
            if (location == null) {
                location = parent.getLocation();
            }
            if (costCenter == null) {
                costCenter = parent.getCostCenter();
            }
            if (departmentId == null) {
                departmentId = parent.getDepartmentId();
            }
            if (!StringUtils.hasText(fundSource)) {
                fundSource = parent.getFundSource();
            }
        }
        if (campus == null && location != null && location.getCampus() != null) {
            campus = location.getCampus();
        }
        if (campus != null && location != null && location.getCampus() != null
                && !location.getCampus().getId().equals(campus.getId())) {
            throw new InvalidRequestException("Selected location does not belong to the selected campus");
        }

        String assetName = requiredText(command.assetName(), "Property asset name");
        boolean underConstruction = Boolean.TRUE.equals(command.underConstruction());
        boolean isLand = "LAND".equals(propertyType) && parent == null;
        String method = command.depreciationMethod() != null
                ? command.depreciationMethod()
                : (isLand ? METHOD_NONE : METHOD_STRAIGHT_LINE);
        Integer usefulLife = command.usefulLifeMonths() != null
                ? command.usefulLifeMonths()
                : (METHOD_NONE.equalsIgnoreCase(method) ? 0 : defaultPropertyLife(propertyType));
        boolean capitalize = command.capitalize() != null
                ? command.capitalize()
                : (money4(command.acquisitionCost()).signum() > 0 || underConstruction);

        return persistAsset(assetName, null, classification, group, location,
                campus, costCenter, departmentId, fundSource, command.custodian(),
                null, null, null, command.acquisitionCost(),
                command.acquisitionDate(), command.notes(), usefulLife,
                command.residualValue(), method, command.acquisitionDate(),
                command.acquisitionDate(), capitalize, command.budgetId(),
                command.creditAccountNumber(), command.fiscalYearId(), command.parentAssetId(),
                underConstruction);
    }

    @Override
    public Asset commissionAsset(Long assetId, CommissionAssetCommand command) {
        Asset asset = requireAsset(assetId);
        if (STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            throw new InvalidRequestException("A disposed asset cannot be commissioned");
        }
        if (!Boolean.TRUE.equals(asset.getConstructionInProgress())) {
            throw new InvalidRequestException("Asset " + asset.getAssetNumber()
                    + " is not under construction (construction in progress)");
        }
        LocalDate commissionDate = command != null && command.commissionDate() != null
                ? command.commissionDate() : LocalDate.now();
        Long fiscalYearId = accountingService.resolveFiscalYearId(
                commissionDate, command == null ? null : command.fiscalYearId());
        if (command != null && command.depreciationMethod() != null) {
            asset.setDepreciationMethod(normalizeMethod(command.depreciationMethod()));
        }
        if (command != null && command.usefulLifeMonths() != null) {
            if (command.usefulLifeMonths() < 0) {
                throw new InvalidRequestException("Useful life (months) cannot be negative");
            }
            if (!METHOD_NONE.equalsIgnoreCase(asset.getDepreciationMethod()) && command.usefulLifeMonths() == 0) {
                throw new InvalidRequestException("Useful life (months) must be greater than zero");
            }
            asset.setUsefulLifeMonths(command.usefulLifeMonths());
        } else if (!METHOD_NONE.equalsIgnoreCase(asset.getDepreciationMethod())
                && (asset.getUsefulLifeMonths() == null || asset.getUsefulLifeMonths() <= 0)) {
            asset.setUsefulLifeMonths(480);
        }
        if (command != null && command.residualValue() != null) {
            if (command.residualValue().signum() < 0) {
                throw new InvalidRequestException("Residual value cannot be negative");
            }
            if (command.residualValue().compareTo(money4(asset.getAcquisitionCost())) > 0) {
                throw new InvalidRequestException("Residual value cannot exceed the capitalised cost");
            }
            asset.setResidualValue(money4(command.residualValue()));
        }
        accountingService.postCommissioning(asset, commissionDate, fiscalYearId, "COMM-" + asset.getId());
        LocalDate serviceDate = command != null && command.inServiceDate() != null
                ? command.inServiceDate() : commissionDate;
        asset.setConstructionInProgress(false);
        asset.setCommissionDate(commissionDate);
        asset.setInServiceDate(serviceDate);
        asset.setDepreciationStartDate(serviceDate);
        asset.setCapitalized(true);
        asset.setCommissionDate(commissionDate);
        return assetRepository.save(asset);
    }

    private Asset persistAsset(String assetName,
                               String serialNumberInput,
                               AssetClassification classification,
                               AssetGroup group,
                               AssetLocation location,
                               Campus campus,
                               CostCenter costCenter,
                               Long departmentId,
                               String fundSource,
                               String custodian,
                               String condition,
                               String manufacturer,
                               String model,
                               BigDecimal value,
                               LocalDate datePurchased,
                               String notes,
                               Integer usefulLifeMonths,
                               BigDecimal residualValue,
                               String depreciationMethod,
                               LocalDate depreciationStartDate,
                               LocalDate inServiceDate,
                               Boolean capitalizeFlag,
                               Long budgetId,
                               String creditAccountNumber,
                               Long fiscalYearId,
                               Long parentAssetId,
                               boolean constructionInProgress) {
        String classificationCode = requireCode(classification.getCode(), "Classification");
        String groupCode = requireCode(group.getCode(), "Asset group");
        String locationCode = location != null
                ? requireCode(location.getCode(), "Asset location")
                : (campus != null && StringUtils.hasText(campus.getCode())
                    ? campus.getCode().trim().toUpperCase(Locale.ROOT) : "GEN");

        String serialNumber = trimToNull(serialNumberInput);
        if (serialNumber != null && assetRepository.existsBySerialNumberIgnoreCase(serialNumber)) {
            throw new InvalidRequestException(
                    "An asset with serial number " + serialNumber + " already exists");
        }

        long sequence = assetRepository.countByGroupIdAndClassificationId(
                group.getId(), classification.getId()) + 1;
        String assetNumber = buildAssetNumber(locationCode, classificationCode, groupCode, sequence);
        while (assetRepository.existsByAssetNumberIgnoreCase(assetNumber)) {
            sequence++;
            assetNumber = buildAssetNumber(locationCode, classificationCode, groupCode, sequence);
        }

        BigDecimal cost = money4(value);
        boolean capitalize = capitalizeFlag != null ? capitalizeFlag : (cost.signum() > 0 || constructionInProgress);
        if (capitalize && cost.signum() <= 0 && !constructionInProgress) {
            throw new InvalidRequestException("Acquisition cost must be greater than zero to capitalise an asset");
        }
        BigDecimal residual = money4(residualValue);
        if (residual.signum() < 0) {
            throw new InvalidRequestException("Residual value cannot be negative");
        }
        if (capitalize && residual.compareTo(cost) > 0) {
            throw new InvalidRequestException("Residual value cannot exceed the acquisition cost");
        }
        String method = normalizeMethod(depreciationMethod);
        int usefulLife = usefulLifeMonths == null
                ? (METHOD_NONE.equals(method) ? 0 : 60) : usefulLifeMonths;
        if (usefulLife < 0) {
            throw new InvalidRequestException("Useful life (months) cannot be negative");
        }
        if (!METHOD_NONE.equals(method) && usefulLife <= 0) {
            throw new InvalidRequestException("Useful life (months) must be greater than zero");
        }

        Asset asset = new Asset();
        asset.setAssetNumber(assetNumber);
        asset.setAssetName(assetName);
        asset.setSerialNumber(serialNumber);
        asset.setClassification(classification);
        asset.setGroup(group);
        asset.setLocation(location);
        asset.setCampus(campus);
        asset.setCostCenter(costCenter);
        asset.setDepartmentId(departmentId);
        asset.setFundSource(normalizeFundSource(fundSource));
        asset.setCustodian(trimToNull(custodian));
        String normalizedCondition = trimToNull(condition);
        asset.setCondition(normalizedCondition);
        asset.setManufacturer(trimToNull(manufacturer));
        asset.setModel(trimToNull(model));
        asset.setValue(value == null ? null : value.setScale(2, RoundingMode.HALF_UP));
        asset.setDatePurchased(datePurchased);
        asset.setStatus(isNonFunctional(normalizedCondition) ? STATUS_FAULT : STATUS_WORKING);
        asset.setNotes(trimToNull(notes));

        LocalDate serviceDate = inServiceDate != null ? inServiceDate : datePurchased;
        asset.setAcquisitionCost(cost);
        asset.setAccumulatedDepreciation(ZERO);
        asset.setImpairmentAmount(ZERO);
        asset.setResidualValue(residual);
        asset.setUsefulLifeMonths(usefulLife);
        asset.setDepreciationMethod(method);
        asset.setInServiceDate(serviceDate);
        asset.setDepreciationStartDate(depreciationStartDate != null ? depreciationStartDate : serviceDate);
        asset.setCapitalized(capitalize);
        asset.setBudgetId(budgetId);
        asset.setParentAssetId(parentAssetId);
        asset.setConstructionInProgress(constructionInProgress);

        try {
            asset = assetRepository.save(asset);
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException("Asset could not be registered: "
                    + ex.getMostSpecificCause().getMessage());
        }

        if (capitalize && cost.signum() > 0) {
            LocalDate acquisitionDate = datePurchased != null ? datePurchased : LocalDate.now();
            AssetBookTransaction transaction = accountingService.postAcquisition(asset, cost, acquisitionDate,
                    budgetId, creditAccountNumber, fiscalYearId, "ASSET-" + asset.getId());
            if (transaction != null) {
                asset.setAcquisitionJournalEntryId(transaction.getJournalEntryId());
                asset = assetRepository.save(asset);
            }
        }
        return asset;
    }

    // ---- Queries --------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Page<Asset> list(Pageable pageable,
                            String search,
                            String status,
                            Long locationId,
                            Long groupId,
                            Long campusId) {
        Specification<Asset> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(search)) {
                String like = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("assetNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("assetName")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("serialNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("manufacturer")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("model")), like)
                ));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("status")),
                        status.trim().toUpperCase(Locale.ROOT)));
            }
            if (locationId != null) {
                predicates.add(criteriaBuilder.equal(root.get("location").get("id"), locationId));
            }
            if (groupId != null) {
                predicates.add(criteriaBuilder.equal(root.get("group").get("id"), groupId));
            }
            if (campusId != null) {
                predicates.add(criteriaBuilder.equal(root.get("campus").get("id"), campusId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return assetRepository.findAll(specification, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Asset get(Long id) {
        return requireAsset(id);
    }

    @Override
    public Asset update(Long id, UpdateAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset payload is required");
        }
        Asset asset = requireAsset(id);
        boolean disposed = STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus());
        boolean capitalized = Boolean.TRUE.equals(asset.getCapitalized());

        if (disposed) {
            if (command.notes() != null) {
                asset.setNotes(trimToNull(command.notes()));
            }
            return assetRepository.save(asset);
        }

        if (StringUtils.hasText(command.assetName())) {
            asset.setAssetName(command.assetName().trim());
        }
        if (command.serialNumber() != null) {
            String serialNumber = trimToNull(command.serialNumber());
            if (serialNumber != null
                    && assetRepository.existsBySerialNumberIgnoreCaseAndIdNot(serialNumber, id)) {
                throw new InvalidRequestException(
                        "An asset with serial number " + serialNumber + " already exists");
            }
            asset.setSerialNumber(serialNumber);
        }
        if (command.classificationId() != null) {
            asset.setClassification(requireClassification(command.classificationId()));
        }
        if (command.groupId() != null) {
            AssetGroup group = requireGroup(command.groupId());
            validateHierarchy(group);
            asset.setGroup(group);
        }
        if (command.locationId() != null) {
            Long current = asset.getLocation() == null ? null : asset.getLocation().getId();
            if (!Objects.equals(current, command.locationId())) {
                throw new InvalidRequestException(
                        "Asset movement (location, campus or cost centre) must be performed through the asset transfer workflow");
            }
        }
        if (command.campusId() != null) {
            Long current = asset.getCampus() == null ? null : asset.getCampus().getId();
            if (!Objects.equals(current, command.campusId())) {
                throw new InvalidRequestException(
                        "Asset movement (location, campus or cost centre) must be performed through the asset transfer workflow");
            }
        }
        if (command.costCenterId() != null) {
            Long current = asset.getCostCenter() == null ? null : asset.getCostCenter().getId();
            if (!Objects.equals(current, command.costCenterId())) {
                throw new InvalidRequestException(
                        "Asset movement (location, campus or cost centre) must be performed through the asset transfer workflow");
            }
        }
        if (command.departmentId() != null) {
            asset.setDepartmentId(command.departmentId());
        }
        if (command.fundSource() != null) {
            asset.setFundSource(normalizeFundSource(command.fundSource()));
        }
        if (command.custodian() != null) {
            asset.setCustodian(trimToNull(command.custodian()));
        }
        if (command.condition() != null) {
            String condition = trimToNull(command.condition());
            asset.setCondition(condition);
            if (isNonFunctional(condition)) {
                asset.setStatus(STATUS_FAULT);
            }
        }
        if (command.manufacturer() != null) {
            asset.setManufacturer(trimToNull(command.manufacturer()));
        }
        if (command.model() != null) {
            asset.setModel(trimToNull(command.model()));
        }
        if (command.value() != null) {
            if (capitalized) {
                BigDecimal currentValue = asset.getValue() == null ? BigDecimal.ZERO : asset.getValue();
                if (command.value().compareTo(currentValue) != 0) {
                    throw new InvalidRequestException(
                            "The value of a capitalised asset is controlled by the fixed-asset ledger");
                }
            } else {
                asset.setValue(command.value().setScale(2, RoundingMode.HALF_UP));
                asset.setAcquisitionCost(money4(command.value()));
            }
        }
        if (command.datePurchased() != null) {
            asset.setDatePurchased(command.datePurchased());
        }
        if (command.inServiceDate() != null) {
            asset.setInServiceDate(command.inServiceDate());
            if (asset.getDepreciationStartDate() == null) {
                asset.setDepreciationStartDate(command.inServiceDate());
            }
        }
        if (command.usefulLifeMonths() != null) {
            if (command.usefulLifeMonths() <= 0) {
                throw new InvalidRequestException("Useful life (months) must be greater than zero");
            }
            asset.setUsefulLifeMonths(command.usefulLifeMonths());
        }
        if (command.residualValue() != null) {
            if (command.residualValue().signum() < 0) {
                throw new InvalidRequestException("Residual value cannot be negative");
            }
            if (capitalized && command.residualValue().compareTo(money4(asset.getAcquisitionCost())) > 0) {
                throw new InvalidRequestException("Residual value cannot exceed the acquisition cost");
            }
            asset.setResidualValue(money4(command.residualValue()));
        }
        if (command.depreciationMethod() != null) {
            asset.setDepreciationMethod(normalizeMethod(command.depreciationMethod()));
        }
        if (command.notes() != null) {
            asset.setNotes(trimToNull(command.notes()));
        }
        if (StringUtils.hasText(command.status())) {
            String status = command.status().trim().toUpperCase(Locale.ROOT);
            if (STATUS_DISPOSED.equals(status)) {
                throw new InvalidRequestException("Use the disposal workflow to dispose an asset");
            }
            if (!VALID_UPDATE_STATUSES.contains(status)) {
                throw new InvalidRequestException("Invalid asset status: " + command.status());
            }
            asset.setStatus(status);
        }
        if (!StringUtils.hasText(command.status())
                && StringUtils.hasText(command.condition())
                && !isNonFunctional(asset.getCondition())
                && STATUS_FAULT.equalsIgnoreCase(asset.getStatus())) {
            asset.setStatus(STATUS_WORKING);
        }

        try {
            return assetRepository.save(asset);
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException("Asset could not be updated: "
                    + ex.getMostSpecificCause().getMessage());
        }
    }

    // ---- Maintenance ----------------------------------------------------------

    @Override
    public AssetMaintenance maintain(Long assetId, MaintainAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Maintenance payload is required");
        }
        Asset asset = requireAsset(assetId);
        if (STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            throw new InvalidRequestException("A disposed asset cannot be maintained");
        }
        if (command.cost() != null && command.cost().signum() < 0) {
            throw new InvalidRequestException("Maintenance cost cannot be negative");
        }
        boolean capitalize = Boolean.TRUE.equals(command.capitalize());
        if (capitalize) {
            if (!Boolean.TRUE.equals(asset.getCapitalized())) {
                throw new InvalidRequestException("Cannot capitalise maintenance on an uncapitalised asset");
            }
            if (command.cost() == null || command.cost().signum() <= 0) {
                throw new InvalidRequestException("Capitalised maintenance requires a cost greater than zero");
            }
        }
        if (command.condition() != null) {
            asset.setCondition(trimToNull(command.condition()));
        }

        AssetMaintenance maintenance = new AssetMaintenance();
        maintenance.setAsset(asset);
        maintenance.setType(trimToNull(command.type()));
        maintenance.setNotes(trimToNull(command.notes()));
        maintenance.setDateMaintained(command.dateMaintained() != null ? command.dateMaintained() : LocalDate.now());
        maintenance.setMaintainedBy(trimToNull(command.maintainedBy()));
        maintenance.setCost(command.cost());
        maintenance.setCapitalized(capitalize);
        maintenance.setBudgetId(command.budgetId());
        maintenance = maintenanceRepository.saveAndFlush(maintenance);

        if (command.cost() != null && command.cost().signum() > 0) {
            AssetBookTransaction transaction = accountingService.postMaintenance(asset, maintenance, capitalize,
                    command.budgetId(), command.creditAccountNumber(), command.fiscalYearId());
            if (transaction != null) {
                maintenance.setJournalEntryId(transaction.getJournalEntryId());
                maintenance = maintenanceRepository.save(maintenance);
            }
            if (capitalize) {
                asset.setAcquisitionCost(money4(asset.getAcquisitionCost()).add(money4(command.cost())));
                assetRepository.save(asset);
            }
        }

        if (isNonFunctional(asset.getCondition()) || isNonFunctional(command.condition())) {
            asset.setStatus(STATUS_FAULT);
        }
        assetRepository.save(asset);
        return maintenance;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetMaintenance> listMaintenance(Long assetId) {
        requireAsset(assetId);
        return maintenanceRepository.findByAssetIdOrderByDateMaintainedDescIdDesc(assetId);
    }

    // ---- Disposal -------------------------------------------------------------

    @Override
    public AssetDisposal dispose(Long assetId, DisposeAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Disposal payload is required");
        }
        Asset asset = requireAsset(assetId);
        if (STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())
                || disposalRepository.existsByAssetId(assetId)) {
            throw new InvalidRequestException("Asset has already been disposed");
        }
        BigDecimal proceeds = money4(command.saleProceeds());
        if (proceeds.signum() < 0) {
            throw new InvalidRequestException("Sale proceeds cannot be negative");
        }
        LocalDate disposedDate = command.dateDisposed() != null ? command.dateDisposed() : LocalDate.now();

        AssetDisposal disposal = new AssetDisposal();
        disposal.setAsset(asset);
        disposal.setDateDisposed(disposedDate);
        disposal.setDisposalType(trimToNull(command.disposalType()));
        disposal.setReason(trimToNull(command.reason()));
        disposal.setDisposer(trimToNull(command.disposer()));
        disposal.setPermissionPath(trimToNull(command.permissionPath()));
        disposal.setSaleProceeds(proceeds);
        disposal.setBuyer(trimToNull(command.buyer()));
        disposal = disposalRepository.saveAndFlush(disposal);

        BigDecimal netBookValue = Boolean.TRUE.equals(asset.getCapitalized())
                ? money4(asset.getNetBookValue()) : ZERO;
        BigDecimal gainLoss = proceeds.subtract(netBookValue);
        disposal.setNetBookValue(netBookValue);
        disposal.setGainLoss(gainLoss);

        if (Boolean.TRUE.equals(asset.getCapitalized())) {
            AssetBookTransaction transaction = accountingService.postDisposal(asset, disposal, proceeds,
                    command.proceedsAccountNumber(), command.fiscalYearId());
            if (transaction != null) {
                disposal.setJournalEntryId(transaction.getJournalEntryId());
                asset.setDisposalJournalEntryId(transaction.getJournalEntryId());
            }
        }
        disposal = disposalRepository.save(disposal);

        asset.setStatus(STATUS_DISPOSED);
        asset.setDisposalDate(disposedDate);
        assetRepository.save(asset);
        eventPublisher.publishEvent(new AssetDisposedEvent(asset.getId(), disposedDate));
        return disposal;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssetDisposal> listDisposals(Pageable pageable) {
        return disposalRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        BigDecimal totalCost = ZERO;
        BigDecimal totalAccumDep = ZERO;
        BigDecimal totalNbv = ZERO;
        long capitalizedCount = 0;
        for (Asset asset : assetRepository.findByDeletedFalse()) {
            if (STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
                continue;
            }
            if (Boolean.TRUE.equals(asset.getCapitalized())) {
                capitalizedCount++;
                totalCost = totalCost.add(money4(asset.getAcquisitionCost()));
                totalAccumDep = totalAccumDep.add(money4(asset.getAccumulatedDepreciation()));
                totalNbv = totalNbv.add(money4(asset.getNetBookValue()));
            }
        }
        return new DashboardStats(
                assetRepository.countByStatusAndDeletedFalse(STATUS_WORKING),
                assetRepository.countByStatusAndDeletedFalse(STATUS_FAULT),
                assetRepository.countByStatusAndDeletedFalse(STATUS_DISPOSED),
                maintenanceRepository.countByDeletedFalse(),
                disposalRepository.countByDeletedFalse(),
                capitalizedCount,
                transferRepository.countByApprovalStatusAndDeletedFalse(TRANSFER_PENDING),
                totalCost, totalAccumDep, totalNbv);
    }

    // ---- Impairment -----------------------------------------------------------

    @Override
    public AssetImpairment impair(Long assetId, ImpairAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Impairment payload is required");
        }
        Asset asset = requireAsset(assetId);
        if (STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            throw new InvalidRequestException("A disposed asset cannot be impaired");
        }
        if (!Boolean.TRUE.equals(asset.getCapitalized())) {
            throw new InvalidRequestException("Only capitalised assets can be impaired");
        }
        BigDecimal amount = money4(command.amount());
        if (amount.signum() <= 0) {
            throw new InvalidRequestException("Impairment amount must be greater than zero");
        }
        BigDecimal carryingBefore = money4(asset.getNetBookValue());
        if (amount.compareTo(carryingBefore) > 0) {
            throw new InvalidRequestException("Impairment amount " + amount.toPlainString()
                    + " exceeds the carrying amount " + carryingBefore.toPlainString());
        }
        LocalDate date = command.impairmentDate() != null ? command.impairmentDate() : LocalDate.now();
        BigDecimal carryingAfter = carryingBefore.subtract(amount);

        AssetImpairment impairment = new AssetImpairment();
        impairment.setAsset(asset);
        impairment.setImpairmentDate(date);
        impairment.setAmount(amount);
        impairment.setReason(trimToNull(command.reason()));
        impairment.setCarryingBefore(carryingBefore);
        impairment.setCarryingAfter(carryingAfter);
        impairment.setCampusId(asset.getCampus() == null ? null : asset.getCampus().getId());
        impairment.setCostCenterId(asset.getCostCenter() == null ? null : asset.getCostCenter().getId());
        impairment = impairmentRepository.saveAndFlush(impairment);

        AssetBookTransaction transaction = accountingService.postImpairment(asset, impairment, command.fiscalYearId());
        if (transaction != null) {
            impairment.setJournalEntryId(transaction.getJournalEntryId());
            impairment = impairmentRepository.save(impairment);
        }
        asset.setImpairmentAmount(money4(asset.getImpairmentAmount()).add(amount));
        assetRepository.save(asset);
        return impairment;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetImpairment> listImpairments(Long assetId) {
        requireAsset(assetId);
        return impairmentRepository.findByAssetIdOrderByImpairmentDateDescIdDesc(assetId);
    }

    // ---- Depreciation ---------------------------------------------------------

    @Override
    public DepreciationRunResult runDepreciation(RunDepreciationCommand command) {
        LocalDate runDate = command != null && command.runDate() != null ? command.runDate() : LocalDate.now();
        Long requestedFy = command == null ? null : command.fiscalYearId();
        Long fiscalYearId = accountingService.resolveFiscalYearId(runDate, requestedFy);

        int processed = 0;
        int depreciated = 0;
        int journals = 0;
        BigDecimal total = ZERO;
        for (Asset asset : assetRepository.findByDeletedFalse()) {
            if (!Boolean.TRUE.equals(asset.getCapitalized())
                    || STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())
                    || Boolean.TRUE.equals(asset.getConstructionInProgress())
                    || METHOD_NONE.equalsIgnoreCase(asset.getDepreciationMethod())) {
                continue;
            }
            LocalDate start = depreciationStart(asset);
            if (start == null || start.isAfter(runDate)) {
                continue;
            }
            processed++;
            int usefulLife = asset.getUsefulLifeMonths() == null || asset.getUsefulLifeMonths() <= 0
                    ? 60 : asset.getUsefulLifeMonths();
            int targetMonths = Math.min(monthsInclusive(start, runDate), usefulLife);
            int alreadyMonths = asset.getLastDepreciationDate() == null
                    ? 0 : Math.min(Math.max(0, monthsInclusive(start, asset.getLastDepreciationDate())), usefulLife);
            int newMonths = targetMonths - alreadyMonths;
            if (newMonths <= 0) {
                continue;
            }
            BigDecimal cost = money4(asset.getAcquisitionCost());
            BigDecimal depreciableBase = cost.subtract(money4(asset.getResidualValue()))
                    .subtract(money4(asset.getImpairmentAmount()));
            if (depreciableBase.signum() <= 0) {
                asset.setLastDepreciationDate(runDate);
                assetRepository.save(asset);
                continue;
            }
            BigDecimal monthly = depreciableBase.divide(BigDecimal.valueOf(usefulLife), 4, RoundingMode.HALF_UP);
            BigDecimal amount = monthly.multiply(BigDecimal.valueOf(newMonths));
            BigDecimal remaining = depreciableBase.subtract(money4(asset.getAccumulatedDepreciation()));
            if (amount.compareTo(remaining) > 0) {
                amount = remaining;
            }
            if (amount.signum() > 0) {
                String description = "Depreciation of asset " + asset.getAssetNumber()
                        + " for " + newMonths + " month(s)";
                AssetBookTransaction transaction = accountingService.postDepreciation(asset, amount, runDate,
                        description, fiscalYearId, "DEP-" + asset.getId() + "-" + YearMonth.from(runDate));
                if (transaction != null) {
                    journals++;
                }
                asset.setAccumulatedDepreciation(money4(asset.getAccumulatedDepreciation()).add(amount));
                asset.setLastDepreciationDate(runDate);
                assetRepository.save(asset);
                total = total.add(amount);
                depreciated++;
            } else {
                asset.setLastDepreciationDate(runDate);
                assetRepository.save(asset);
            }
        }
        return new DepreciationRunResult(runDate, fiscalYearId, processed, depreciated, journals, total);
    }

    // ---- Transfers ------------------------------------------------------------

    @Override
    public AssetTransfer requestTransfer(Long assetId, CreateAssetTransferCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Transfer payload is required");
        }
        Asset asset = requireAsset(assetId);
        if (STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            throw new InvalidRequestException("A disposed asset cannot be transferred");
        }
        if (transferRepository.existsByAssetIdAndApprovalStatusIn(assetId,
                List.of(TRANSFER_PENDING, TRANSFER_APPROVED))) {
            throw new InvalidRequestException("An active transfer already exists for this asset");
        }
        if (command.toCampusId() == null) {
            throw new InvalidRequestException("Destination campus is required");
        }
        Campus toCampus = resolveCampusNullable(command.toCampusId());
        if (toCampus == null) {
            throw new RecordNotFoundException("Destination campus not found: " + command.toCampusId());
        }
        Long fromCampusId = asset.getCampus() == null ? null : asset.getCampus().getId();
        boolean sameCampus = toCampus.getId().equals(fromCampusId);
        boolean sameLocation = command.toLocationId() == null
                || (asset.getLocation() != null && asset.getLocation().getId().equals(command.toLocationId()));
        boolean sameCostCenter = command.toCostCenterId() == null
                || (asset.getCostCenter() != null && asset.getCostCenter().getId().equals(command.toCostCenterId()));
        boolean sameDepartment = command.toDepartmentId() == null
                || Objects.equals(asset.getDepartmentId(), command.toDepartmentId());
        boolean sameFundSource = command.toFundSource() == null
                || Objects.equals(normalizeFundSource(asset.getFundSource()), normalizeFundSource(command.toFundSource()));
        if (sameCampus && sameLocation && sameCostCenter && sameDepartment && sameFundSource) {
            throw new InvalidRequestException("The asset already has the requested campus, location and ownership dimensions");
        }
        AssetLocation toLocation = null;
        if (command.toLocationId() != null) {
            toLocation = requireLocation(command.toLocationId());
            if (toLocation.getCampus() != null && !toLocation.getCampus().getId().equals(toCampus.getId())) {
                throw new InvalidRequestException("Destination location does not belong to the destination campus");
            }
        } else if (asset.getLocation() != null && asset.getLocation().getCampus() != null
                && !asset.getLocation().getCampus().getId().equals(toCampus.getId())) {
            throw new InvalidRequestException(
                    "A destination location belonging to the destination campus is required");
        }
        CostCenter toCostCenter = resolveCostCenterNullable(command.toCostCenterId());
        if (command.toDepartmentId() != null && command.toDepartmentId() <= 0) {
            throw new InvalidRequestException("Invalid destination department");
        }

        String fromFundSource = normalizeFundSource(asset.getFundSource());
        String toFundSource = normalizeFundSource(command.toFundSource());
        if (toFundSource == null) {
            toFundSource = fromFundSource;
        }
        boolean restrictedFunding = isRestrictedFunding(fromFundSource);
        if (restrictedFunding && !StringUtils.hasText(command.fundingClearanceReference())) {
            throw new InvalidRequestException(
                    "Assets funded from grants/federal funds require a funding clearance approval reference before transfer");
        }

        AssetTransfer transfer = new AssetTransfer();
        transfer.setAsset(asset);
        transfer.setFromCampus(asset.getCampus());
        transfer.setFromLocation(asset.getLocation());
        transfer.setFromCostCenter(asset.getCostCenter());
        transfer.setFromDepartmentId(asset.getDepartmentId());
        transfer.setFromFundSource(fromFundSource);
        transfer.setToCampus(toCampus);
        transfer.setToLocation(toLocation);
        transfer.setToCostCenter(toCostCenter);
        transfer.setToDepartmentId(command.toDepartmentId());
        transfer.setToFundSource(toFundSource);
        transfer.setReason(trimToNull(command.reason()));
        transfer.setRequestDate(command.requestedDate() != null ? command.requestedDate() : LocalDate.now());
        transfer.setRequestedBy(StringUtils.hasText(command.requestedBy())
                ? command.requestedBy().trim() : "Asset Management");
        transfer.setApprovalStatus(TRANSFER_PENDING);
        transfer.setApprovalReference(trimToNull(command.approvalReference()));
        transfer.setApprovalDocumentPath(trimToNull(command.approvalDocumentPath()));
        transfer.setFundingClearanceReference(trimToNull(command.fundingClearanceReference()));
        transfer.setEffectiveDate(command.effectiveDate());
        transfer.setTransferType(resolveTransferType(asset.getCampus(), toCampus));
        return transferRepository.save(transfer);
    }

    @Override
    public AssetTransfer approveTransfer(Long transferId, ApproveAssetTransferCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Approval payload is required");
        }
        AssetTransfer transfer = requireTransfer(transferId);
        if (!TRANSFER_PENDING.equalsIgnoreCase(transfer.getApprovalStatus())) {
            throw new InvalidRequestException("Only PENDING transfers can be approved (current: "
                    + transfer.getApprovalStatus() + ")");
        }
        Asset asset = transfer.getAsset();
        if (asset == null || STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            throw new InvalidRequestException("The asset is disposed and can no longer be transferred");
        }
        String approvedBy = requiredText(command.approvedBy(), "Approver");
        LocalDate approvalDate = command.approvalDate() != null ? command.approvalDate() : LocalDate.now();
        LocalDate effectiveDate = command.effectiveDate() != null ? command.effectiveDate() : transfer.getEffectiveDate();
        if (effectiveDate == null) {
            throw new InvalidRequestException("Effective transfer date is required before approval");
        }
        if (!approvalDate.isBefore(effectiveDate)) {
            throw new InvalidRequestException(
                    "Approval must precede the physical transfer: approval date " + approvalDate
                            + " must be earlier than the effective transfer date " + effectiveDate);
        }
        if (command.fundingClearanceReference() != null) {
            transfer.setFundingClearanceReference(trimToNull(command.fundingClearanceReference()));
        }
        if (isRestrictedFunding(transfer.getFromFundSource())
                && !StringUtils.hasText(transfer.getFundingClearanceReference())) {
            throw new InvalidRequestException(
                    "Grant/federal funded assets require a funding clearance reference before approval");
        }
        transfer.setApprovedBy(approvedBy);
        transfer.setApprovalDate(approvalDate);
        transfer.setEffectiveDate(effectiveDate);
        if (command.approvalReference() != null) {
            transfer.setApprovalReference(trimToNull(command.approvalReference()));
        }
        if (command.approvalDocumentPath() != null) {
            transfer.setApprovalDocumentPath(trimToNull(command.approvalDocumentPath()));
        }
        transfer.setTransferType(resolveTransferType(transfer.getFromCampus(), transfer.getToCampus()));
        transfer.setDepreciationCutoffDate(cutoffDate(effectiveDate));
        transfer.setApprovalStatus(TRANSFER_APPROVED);
        return transferRepository.save(transfer);
    }

    @Override
    public AssetTransfer rejectTransfer(Long transferId, RejectAssetTransferCommand command) {
        AssetTransfer transfer = requireTransfer(transferId);
        if (!TRANSFER_PENDING.equalsIgnoreCase(transfer.getApprovalStatus())
                && !TRANSFER_APPROVED.equalsIgnoreCase(transfer.getApprovalStatus())) {
            throw new InvalidRequestException("Only PENDING or APPROVED transfers can be rejected");
        }
        String reason = command == null ? null : trimToNull(command.reason());
        if (!StringUtils.hasText(reason)) {
            throw new InvalidRequestException("Rejection reason is required");
        }
        transfer.setApprovalStatus(TRANSFER_REJECTED);
        transfer.setRejectionReason(reason);
        if (command != null && StringUtils.hasText(command.rejectedBy())) {
            transfer.setApprovedBy(command.rejectedBy().trim());
        }
        return transferRepository.save(transfer);
    }

    @Override
    public AssetTransfer executeTransfer(Long transferId, ExecuteAssetTransferCommand command) {
        AssetTransfer transfer = requireTransfer(transferId);
        if (!TRANSFER_APPROVED.equalsIgnoreCase(transfer.getApprovalStatus())) {
            throw new InvalidRequestException("Only APPROVED transfers can be executed (current: "
                    + transfer.getApprovalStatus() + ")");
        }
        Asset asset = transfer.getAsset();
        if (asset == null || STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            throw new InvalidRequestException("A disposed asset cannot be transferred");
        }
        LocalDate effectiveDate = transfer.getEffectiveDate();
        if (effectiveDate == null) {
            throw new InvalidRequestException("Effective transfer date is required");
        }
        if (transfer.getApprovalDate() == null || !transfer.getApprovalDate().isBefore(effectiveDate)) {
            throw new InvalidRequestException(
                    "Transfer cannot be executed: approval must be dated before the physical transfer date");
        }
        if (isRestrictedFunding(transfer.getFromFundSource())
                && !StringUtils.hasText(transfer.getFundingClearanceReference())) {
            throw new InvalidRequestException(
                    "Grant/federal funded assets require a funding clearance reference before execution");
        }
        Long currentCampusId = asset.getCampus() == null ? null : asset.getCampus().getId();
        Long fromCampusId = transfer.getFromCampus() == null ? null : transfer.getFromCampus().getId();
        if (!Objects.equals(currentCampusId, fromCampusId)) {
            throw new InvalidRequestException(
                    "The asset's campus changed after this transfer was requested; cancel and create a new transfer");
        }
        AssetLocation toLocation = transfer.getToLocation();
        if (toLocation == null && asset.getLocation() != null && asset.getLocation().getCampus() != null
                && !asset.getLocation().getCampus().getId().equals(transfer.getToCampus().getId())) {
            throw new InvalidRequestException("A destination location for the receiving campus is required");
        }

        Long fiscalYearId = accountingService.resolveFiscalYearId(effectiveDate,
                command == null ? null : command.fiscalYearId());
        Campus toCampus = transfer.getToCampus();
        Long newCampusId = toCampus.getId();
        Long newCostCenterId = transfer.getToCostCenter() != null
                ? transfer.getToCostCenter().getId()
                : (asset.getCostCenter() == null ? null : asset.getCostCenter().getId());
        Long oldCampusId = currentCampusId;
        Long oldCostCenterId = asset.getCostCenter() == null ? null : asset.getCostCenter().getId();

        LocalDate cutoff = transfer.getDepreciationCutoffDate() != null
                ? transfer.getDepreciationCutoffDate() : cutoffDate(effectiveDate);
        transfer.setDepreciationCutoffDate(cutoff);
        boolean beforeOrOnCutoff = !effectiveDate.isAfter(cutoff);
        BigDecimal monthly = Boolean.TRUE.equals(asset.getCapitalized()) ? monthlyDepreciation(asset) : ZERO;
        boolean capitalized = Boolean.TRUE.equals(asset.getCapitalized());

        if (capitalized) {
            boolean currentMonthAccrued = asset.getLastDepreciationDate() != null
                    && YearMonth.from(asset.getLastDepreciationDate()).equals(YearMonth.from(effectiveDate));
            if (!beforeOrOnCutoff) {
                // After cutoff: transferor retains the current period depreciation in full.
                BigDecimal postedNow = ZERO;
                if (!currentMonthAccrued && monthly.signum() > 0) {
                    AssetBookTransaction accrual = accountingService.postDepreciationAtDimension(asset,
                            oldCampusId, oldCostCenterId, monthly, effectiveDate,
                            "Current-period depreciation retained by transferor campus (transfer after cutoff) - "
                                    + asset.getAssetNumber(),
                            fiscalYearId, "TRF-" + transfer.getId() + "-CUTOFF");
                    if (accrual != null) {
                        postedNow = monthly;
                        asset.setAccumulatedDepreciation(money4(asset.getAccumulatedDepreciation()).add(monthly));
                        asset.setLastDepreciationDate(effectiveDate);
                    }
                }
                transfer.setDepreciationHandling("TRANSFEROR_RETAINS_CURRENT_PERIOD");
                transfer.setCurrentPeriodDepreciation(currentMonthAccrued ? monthly : postedNow);
            } else {
                // On/before cutoff: current-period depreciation accrued at the transferor is reallocated.
                BigDecimal accrued = currentMonthAccrued ? monthly : ZERO;
                if (accrued.signum() > 0) {
                    accountingService.postDepreciationReclass(asset,
                            oldCampusId, oldCostCenterId, newCampusId, newCostCenterId,
                            accrued, effectiveDate,
                            "Current-period depreciation reallocated to receiving campus (transfer on/before cutoff) - "
                                    + asset.getAssetNumber(),
                            fiscalYearId, "TRF-" + transfer.getId() + "-RECLASS");
                }
                transfer.setDepreciationHandling("RECLASS_CURRENT_PERIOD");
                transfer.setCurrentPeriodDepreciation(accrued);
            }
        } else {
            transfer.setDepreciationHandling("NOT_CAPITALIZED");
            transfer.setCurrentPeriodDepreciation(ZERO);
        }

        AssetBookTransaction reclassTransaction = accountingService.postTransfer(asset, transfer, fiscalYearId);
        if (reclassTransaction != null) {
            transfer.setJournalEntryId(reclassTransaction.getJournalEntryId());
        }

        asset.setCampus(toCampus);
        if (toLocation != null) {
            asset.setLocation(toLocation);
        }
        if (transfer.getToCostCenter() != null) {
            asset.setCostCenter(transfer.getToCostCenter());
        }
        if (transfer.getToDepartmentId() != null) {
            asset.setDepartmentId(transfer.getToDepartmentId());
        }
        if (StringUtils.hasText(transfer.getToFundSource())) {
            asset.setFundSource(transfer.getToFundSource());
        }
        assetRepository.save(asset);

        transfer.setApprovalStatus(TRANSFER_COMPLETED);
        transfer.setCompletedBy(command != null && StringUtils.hasText(command.completedBy())
                ? command.completedBy().trim() : "Asset Management");
        transfer.setCompletedDate(LocalDate.now());
        transfer = transferRepository.save(transfer);

        eventPublisher.publishEvent(new AssetTransferCompletedEvent(asset.getId(),
                newCampusId,
                toLocation == null ? null : toLocation.getId(),
                transfer.getToCostCenter() == null ? null : transfer.getToCostCenter().getId(),
                transfer.getToDepartmentId(),
                transfer.getToFundSource()));
        return transfer;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssetTransfer> listTransfers(Pageable pageable) {
        return transferRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetTransfer> listAssetTransfers(Long assetId) {
        requireAsset(assetId);
        return transferRepository.findByAssetIdOrderByIdDesc(assetId);
    }

    // ---- Ledger & reconciliation ----------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<AssetBookTransaction> ledger(Long assetId) {
        requireAsset(assetId);
        return bookTransactionRepository.findByAssetIdOrderByEventDateDescIdDesc(assetId);
    }

    @Override
    @Transactional(readOnly = true)
    public AssetAccountingService.ReconciliationReport reconciliation(Long fiscalYearId) {
        return accountingService.reconcile(fiscalYearId);
    }

    @Override
    public void syncCustodian(Long assetId, String custodian) {
        if (assetId == null) {
            return;
        }
        Asset asset = assetRepository.findByIdAndDeletedFalse(assetId).orElse(null);
        if (asset == null || STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            return;
        }
        asset.setCustodian(trimToNull(custodian));
        assetRepository.save(asset);
    }

    // ---- Fleet master-data helpers --------------------------------------------

    private AssetClassification ensureClassification(String code, String name) {
        AssetClassification existing = classificationRepository.findByCodeIgnoreCase(code)
                .filter(item -> !item.isDeleted()).orElse(null);
        if (existing != null) {
            return existing;
        }
        AssetClassification classification = new AssetClassification();
        classification.setCode(code);
        classification.setClassification(name);
        classification.setNotes("System classification used by Fleet Management vehicle capitalisation");
        return classificationRepository.save(classification);
    }

    private AssetCategory ensureCategory(String code, String name) {
        AssetCategory existing = categoryRepository.findByCodeIgnoreCase(code)
                .filter(item -> !item.isDeleted()).orElse(null);
        if (existing != null) {
            return existing;
        }
        AssetCategory category = new AssetCategory();
        category.setCode(code);
        category.setCategory(name);
        category.setNotes("System category used by Fleet Management vehicle capitalisation");
        return categoryRepository.save(category);
    }

    private AssetType ensureType(AssetCategory category, String code, String name) {
        AssetType existing = typeRepository.findByCodeIgnoreCase(code)
                .filter(item -> !item.isDeleted()).orElse(null);
        if (existing != null) {
            if (existing.getCategory() == null) {
                existing.setCategory(category);
                return typeRepository.save(existing);
            }
            return existing;
        }
        AssetType type = new AssetType();
        type.setCategory(category);
        type.setCode(code);
        type.setTypeName(name);
        type.setNotes("System type used by Fleet Management vehicle capitalisation");
        return typeRepository.save(type);
    }

    private AssetGroup ensureGroup(AssetType type, String code, String name) {
        AssetGroup existing = groupRepository.findByCodeIgnoreCase(code)
                .filter(item -> !item.isDeleted()).orElse(null);
        if (existing != null) {
            return existing;
        }
        AssetGroup group = new AssetGroup();
        group.setType(type);
        group.setCode(code);
        group.setGroupName(name);
        group.setNotes("System group used by Fleet Management vehicle capitalisation");
        return groupRepository.save(group);
    }

    private String[] propertyClassification(String propertyType) {
        return switch (propertyType) {
            case "LAND" -> new String[]{"LAND", "Land"};
            case "INFRASTRUCTURE", "INFR", "INFRA" -> new String[]{"INFR", "Infrastructure"};
            case "OTHER" -> new String[]{"PROP", "Other Property"};
            default -> new String[]{"BLDG", "Buildings"};
        };
    }

    private int defaultPropertyLife(String propertyType) {
        return switch (propertyType) {
            case "LAND" -> 0;
            case "INFRASTRUCTURE", "INFR", "INFRA" -> 240;
            case "OTHER" -> 120;
            default -> 480;
        };
    }

    private AssetLocation resolveFleetLocation(Campus campus) {
        if (campus == null) {
            return null;
        }
        AssetLocation existing = locationRepository.findFirstByCampusIdAndDeletedFalse(campus.getId()).orElse(null);
        if (existing != null) {
            return existing;
        }
        String baseCode = "FLT-" + (StringUtils.hasText(campus.getCode())
                ? campus.getCode().trim().toUpperCase(Locale.ROOT) : campus.getId());
        String code = baseCode;
        int suffix = 1;
        while (locationRepository.existsByCodeIgnoreCase(code)) {
            code = baseCode + "-" + (++suffix);
        }
        AssetLocation location = new AssetLocation();
        location.setCode(code);
        location.setLocationName(campus.getName() + " Fleet Yard");
        location.setArea("Fleet");
        location.setCampus(campus);
        location.setNotes("Auto-created location for fleet vehicles");
        return locationRepository.save(location);
    }

    // ---- Helpers --------------------------------------------------------------

    private LocalDate depreciationStart(Asset asset) {
        if (asset.getDepreciationStartDate() != null) {
            return asset.getDepreciationStartDate();
        }
        if (asset.getInServiceDate() != null) {
            return asset.getInServiceDate();
        }
        return asset.getDatePurchased();
    }

    private BigDecimal monthlyDepreciation(Asset asset) {
        if (!Boolean.TRUE.equals(asset.getCapitalized())
                || Boolean.TRUE.equals(asset.getConstructionInProgress())
                || METHOD_NONE.equalsIgnoreCase(asset.getDepreciationMethod())) {
            return ZERO;
        }
        int usefulLife = asset.getUsefulLifeMonths() == null || asset.getUsefulLifeMonths() <= 0
                ? 60 : asset.getUsefulLifeMonths();
        BigDecimal base = money4(asset.getAcquisitionCost())
                .subtract(money4(asset.getResidualValue()))
                .subtract(money4(asset.getImpairmentAmount()));
        if (base.signum() <= 0) {
            return ZERO;
        }
        return base.divide(BigDecimal.valueOf(usefulLife), 4, RoundingMode.HALF_UP);
    }

    private int monthsInclusive(LocalDate start, LocalDate end) {
        return (end.getYear() - start.getYear()) * 12 + (end.getMonthValue() - start.getMonthValue()) + 1;
    }

    private LocalDate cutoffDate(LocalDate effectiveDate) {
        int day = Math.max(1, Math.min(depreciationCutoffDay, effectiveDate.lengthOfMonth()));
        return LocalDate.of(effectiveDate.getYear(), effectiveDate.getMonthValue(), day);
    }

    private String resolveTransferType(Campus fromCampus, Campus toCampus) {
        Long fromEntity = fromCampus == null ? null : fromCampus.getLegalEntityId();
        Long toEntity = toCampus == null ? null : toCampus.getLegalEntityId();
        if (fromEntity != null && toEntity != null && !fromEntity.equals(toEntity)) {
            return "INTER_ENTITY";
        }
        return "INTRA_ENTITY";
    }

    private boolean isRestrictedFunding(String fundSource) {
        if (!StringUtils.hasText(fundSource)) {
            return false;
        }
        String normalized = fundSource.trim().toUpperCase(Locale.ROOT);
        return normalized.contains("GRANT") || normalized.contains("FEDERAL") || normalized.contains("DONOR");
    }

    private String normalizeFundSource(String fundSource) {
        return StringUtils.hasText(fundSource) ? fundSource.trim().toUpperCase(Locale.ROOT) : null;
    }

    private String normalizeMethod(String method) {
        if (!StringUtils.hasText(method)) {
            return METHOD_STRAIGHT_LINE;
        }
        String normalized = method.trim().toUpperCase(Locale.ROOT);
        if (!VALID_DEPRECIATION_METHODS.contains(normalized)) {
            throw new InvalidRequestException("Unsupported depreciation method: " + method
                    + " (supported: STRAIGHT_LINE, NONE)");
        }
        return normalized;
    }

    private Asset requireAsset(Long id) {
        return assetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Asset not found with id: " + id));
    }

    private AssetTransfer requireTransfer(Long id) {
        return transferRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Asset transfer not found with id: " + id));
    }

    private AssetClassification requireClassification(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Asset classification is required");
        }
        return classificationRepository.findById(id)
                .filter(classification -> !classification.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset classification not found with id: " + id));
    }

    private AssetGroup requireGroup(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Asset group is required");
        }
        return groupRepository.findById(id)
                .filter(group -> !group.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Asset group not found with id: " + id));
    }

    private AssetLocation requireLocation(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Asset location is required");
        }
        return locationRepository.findById(id)
                .filter(location -> !location.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Asset location not found with id: " + id));
    }

    private Campus resolveCampusNullable(Long campusId) {
        if (campusId == null) {
            return null;
        }
        Campus campus = campusRepository.findById(campusId)
                .orElseThrow(() -> new RecordNotFoundException("Campus not found with id: " + campusId));
        if (campus.isDeleted()) {
            throw new RecordNotFoundException("Campus not found with id: " + campusId);
        }
        return campus;
    }

    private CostCenter resolveCostCenterNullable(Long costCenterId) {
        if (costCenterId == null) {
            return null;
        }
        return costCenterRepository.findByIdAndDeletedFalse(costCenterId)
                .orElseThrow(() -> new RecordNotFoundException("Cost centre not found with id: " + costCenterId));
    }

    private void validateHierarchy(AssetGroup group) {
        AssetType type = group.getType();
        if (type == null || type.isDeleted()) {
            throw new InvalidRequestException(
                    "Asset group is not linked to a valid asset type");
        }
        if (type.getCategory() == null || type.getCategory().isDeleted()) {
            throw new InvalidRequestException(
                    "Asset type is not linked to a valid asset category");
        }
    }

    private String buildAssetNumber(String locationCode,
                                    String classificationCode,
                                    String groupCode,
                                    long sequence) {
        return locationCode + "/" + classificationCode + "/" + groupCode + "/" + sequence;
    }

    private String requireCode(String code, String label) {
        if (!StringUtils.hasText(code)) {
            throw new InvalidRequestException(
                    label + " code is required to generate an asset number");
        }
        return code.trim();
    }

    private boolean isNonFunctional(String condition) {
        return StringUtils.hasText(condition)
                && CONDITION_NON_FUNCTIONAL.equalsIgnoreCase(condition.trim());
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String requiredText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.trim();
    }

    private BigDecimal money4(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(4, RoundingMode.HALF_UP);
    }
}
