package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.SelectionScheme;
import com.edupack.Recruitment.context.Repositories.SelectionSchemeRepository;
import com.edupack.Recruitment.context.services.SelectionSchemeService;
import com.edupack.Recruitment.context.services.commands.SaveSelectionSchemeCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class SelectionSchemeServiceImpl implements SelectionSchemeService {

    private final SelectionSchemeRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<SelectionScheme> findAll() {
        return repository.findByDeletedFalseOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SelectionScheme> findAll(Pageable pageable, String searchQuery) {
        String query = searchQuery == null ? "" : searchQuery.trim().toLowerCase(Locale.ROOT);
        return repository.findAll((root, cq, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (!query.isEmpty()) {
                String like = "%" + query + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("description")), like)));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        }, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public SelectionScheme findById(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Selection scheme not found: " + id));
    }

    @Override
    public SelectionScheme create(SaveSelectionSchemeCommand command) {
        SelectionScheme scheme = new SelectionScheme();
        apply(scheme, command, null);
        scheme.setActive(true);
        scheme.setDeleted(false);
        return repository.save(scheme);
    }

    @Override
    public SelectionScheme update(Long id, SaveSelectionSchemeCommand command) {
        SelectionScheme scheme = findById(id);
        apply(scheme, command, id);
        return repository.save(scheme);
    }

    @Override
    public SelectionScheme setActive(Long id, boolean active) {
        SelectionScheme scheme = findById(id);
        scheme.setActive(active);
        scheme.setStatus(active ? "ACTIVE" : "INACTIVE");
        return repository.save(scheme);
    }

    @Override
    public void softDelete(Long id) {
        SelectionScheme scheme = findById(id);
        scheme.setDeleted(true);
        scheme.setActive(false);
        scheme.setStatus("INACTIVE");
        repository.save(scheme);
    }

    private void apply(SelectionScheme scheme, SaveSelectionSchemeCommand command, Long currentId) {
        if (command == null) {
            throw new InvalidRequestException("Selection scheme payload is required");
        }
        String name = command.name() == null ? "" : command.name().trim();
        if (!StringUtils.hasText(name)) {
            throw new InvalidRequestException("Selection scheme name is required");
        }
        repository.findFirstByNameIgnoreCaseAndDeletedFalse(name)
                .filter(existing -> currentId == null || !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("A selection scheme named " + name + " already exists");
                });
        int academic = normalizeWeight(command.academicWeight(), "Academic weight");
        int experience = normalizeWeight(command.experienceWeight(), "Experience weight");
        int interview = normalizeWeight(command.interviewWeight(), "Interview weight");
        if (academic + experience + interview != 100) {
            throw new InvalidRequestException("Selection scheme weights must add up to 100 (currently "
                    + (academic + experience + interview) + ")");
        }
        int minimum = command.minimumScore() == null ? 50 : command.minimumScore();
        if (minimum < 0 || minimum > 100) {
            throw new InvalidRequestException("Minimum score must be between 0 and 100");
        }
        String status = StringUtils.hasText(command.status())
                ? command.status().trim().toUpperCase(Locale.ROOT) : "ACTIVE";
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            throw new InvalidRequestException("Status must be ACTIVE or INACTIVE");
        }
        scheme.setName(name);
        scheme.setDescription(command.description() == null ? null : command.description().trim());
        scheme.setAcademicWeight(academic);
        scheme.setExperienceWeight(experience);
        scheme.setInterviewWeight(interview);
        scheme.setMinimumScore(minimum);
        scheme.setStatus(status);
        scheme.setActive(status.equals("ACTIVE"));
    }

    private int normalizeWeight(Integer value, String label) {
        int weight = value == null ? 0 : value;
        if (weight < 0 || weight > 100) {
            throw new InvalidRequestException(label + " must be between 0 and 100");
        }
        return weight;
    }
}
