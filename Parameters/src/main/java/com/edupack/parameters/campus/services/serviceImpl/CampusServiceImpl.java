package com.edupack.parameters.campus.services.serviceImpl; // Package serviceImpl

import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import com.edupack.parameters.campus.services.CampusService;
import com.edupack.parameters.campus.services.commands.CreateCampusCommand;
import com.edupack.parameters.institute.context.Institute;
import com.edupack.parameters.institute.context.InstituteRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CampusServiceImpl implements CampusService {

    private final CampusRepository campusRepository;
    private final InstituteRepository instituteRepository;

    @Override
    public List<Campus> findAll() {
        return campusRepository.findAll();
    }

    @Override
    public Page<Campus> findAll(Pageable pageable, String searchQuery) {
        Specification<Campus> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            // Exclude soft-deleted records (BaseEntity.deleted)
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            // Free-text search across the visible identity/location columns
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("city")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("country")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("state")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return campusRepository.findAll(spec, pageable);
    }

    @Override
    public Campus findById(Long id) {
        return campusRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Campus not found with id: " + id));
    }

    @Override
    public Campus create(CreateCampusCommand command) {
        Campus campus = Campus.fromCommand(command);
        linkInstitute(campus, command);
        return campusRepository.save(campus);
    }

    @Override
    public Campus update(Long id, CreateCampusCommand command) {
        Campus campus = findById(id);
        campus.update(command);
        linkInstitute(campus, command);
        return campusRepository.save(campus);
    }

    private void linkInstitute(Campus campus, CreateCampusCommand command) {
        if (command.getInstituteId() == null) {
            return;
        }
        Institute institute = instituteRepository.findById(command.getInstituteId())
                .orElseThrow(() -> new RecordNotFoundException("Institute not found with id: " + command.getInstituteId()));
        campus.setInstitute(institute);
    }

    @Override
    public void delete(Long id) {
        Campus campus = findById(id);
        campusRepository.delete(campus);
    }
}
