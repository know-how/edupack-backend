package com.edupack.assetmanagement.services.serviceImpl;

import com.edupack.assetmanagement.Model.AssetCategory;
import com.edupack.assetmanagement.Model.AssetClassification;
import com.edupack.assetmanagement.Model.AssetGroup;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.assetmanagement.Model.AssetType;
import com.edupack.assetmanagement.Repositories.AssetCategoryRepository;
import com.edupack.assetmanagement.Repositories.AssetClassificationRepository;
import com.edupack.assetmanagement.Repositories.AssetGroupRepository;
import com.edupack.assetmanagement.Repositories.AssetLocationRepository;
import com.edupack.assetmanagement.Repositories.AssetRepository;
import com.edupack.assetmanagement.Repositories.AssetTypeRepository;
import com.edupack.assetmanagement.services.AssetConfigurationService;
import com.edupack.assetmanagement.services.commands.AssetGroupCommand;
import com.edupack.assetmanagement.services.commands.AssetLocationCommand;
import com.edupack.assetmanagement.services.commands.AssetTypeCommand;
import com.edupack.assetmanagement.services.commands.CategoryCommand;
import com.edupack.assetmanagement.services.commands.ClassificationCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.campus.Models.Campus;
import com.edupack.parameters.campus.Repositories.CampusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetConfigurationServiceImpl implements AssetConfigurationService {

    private final AssetClassificationRepository classificationRepository;
    private final AssetCategoryRepository categoryRepository;
    private final AssetTypeRepository typeRepository;
    private final AssetGroupRepository groupRepository;
    private final AssetLocationRepository locationRepository;
    private final AssetRepository assetRepository;
    private final CampusRepository campusRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AssetClassification> listClassifications() {
        return classificationRepository.findByDeletedFalseOrderByClassificationAsc();
    }

    @Override
    public AssetClassification createClassification(ClassificationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Classification payload is required");
        }
        AssetClassification classification = new AssetClassification();
        applyClassification(classification, command, null);
        return classificationRepository.save(classification);
    }

    @Override
    public AssetClassification updateClassification(Long id, ClassificationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Classification payload is required");
        }
        AssetClassification classification = requireClassification(id);
        applyClassification(classification, command, id);
        return classificationRepository.save(classification);
    }

    @Override
    public void deleteClassification(Long id) {
        AssetClassification classification = requireClassification(id);
        if (assetRepository.existsByClassificationId(id)) {
            throw new InvalidRequestException(
                    "Classification cannot be deleted because it is assigned to one or more assets");
        }
        deleteSafely(() -> classificationRepository.delete(classification), "Classification");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetCategory> listCategories() {
        return categoryRepository.findByDeletedFalseOrderByCategoryAsc();
    }

    @Override
    public AssetCategory createCategory(CategoryCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Category payload is required");
        }
        AssetCategory category = new AssetCategory();
        applyCategory(category, command, null);
        return categoryRepository.save(category);
    }

    @Override
    public AssetCategory updateCategory(Long id, CategoryCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Category payload is required");
        }
        AssetCategory category = requireCategory(id);
        applyCategory(category, command, id);
        return categoryRepository.save(category);
    }

    @Override
    public void deleteCategory(Long id) {
        AssetCategory category = requireCategory(id);
        if (typeRepository.existsByCategoryId(id)) {
            throw new InvalidRequestException(
                    "Category cannot be deleted because it is assigned to one or more asset types");
        }
        deleteSafely(() -> categoryRepository.delete(category), "Category");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetType> listTypes() {
        return typeRepository.findByDeletedFalseOrderByTypeNameAsc();
    }

    @Override
    public AssetType createType(AssetTypeCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset type payload is required");
        }
        AssetType type = new AssetType();
        applyType(type, command, null);
        return typeRepository.save(type);
    }

    @Override
    public AssetType updateType(Long id, AssetTypeCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset type payload is required");
        }
        AssetType type = requireType(id);
        applyType(type, command, id);
        return typeRepository.save(type);
    }

    @Override
    public void deleteType(Long id) {
        AssetType type = requireType(id);
        if (groupRepository.existsByTypeId(id)) {
            throw new InvalidRequestException(
                    "Asset type cannot be deleted because it is assigned to one or more asset groups");
        }
        deleteSafely(() -> typeRepository.delete(type), "Asset type");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetGroup> listGroups() {
        return groupRepository.findByDeletedFalseOrderByGroupNameAsc();
    }

    @Override
    public AssetGroup createGroup(AssetGroupCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset group payload is required");
        }
        AssetGroup group = new AssetGroup();
        applyGroup(group, command, null);
        return groupRepository.save(group);
    }

    @Override
    public AssetGroup updateGroup(Long id, AssetGroupCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset group payload is required");
        }
        AssetGroup group = requireGroup(id);
        applyGroup(group, command, id);
        return groupRepository.save(group);
    }

    @Override
    public void deleteGroup(Long id) {
        AssetGroup group = requireGroup(id);
        if (assetRepository.existsByGroupId(id)) {
            throw new InvalidRequestException(
                    "Asset group cannot be deleted because it is assigned to one or more assets");
        }
        deleteSafely(() -> groupRepository.delete(group), "Asset group");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetLocation> listLocations() {
        return locationRepository.findByDeletedFalseOrderByLocationNameAsc();
    }

    @Override
    public AssetLocation createLocation(AssetLocationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset location payload is required");
        }
        AssetLocation location = new AssetLocation();
        applyLocation(location, command, null);
        return locationRepository.save(location);
    }

    @Override
    public AssetLocation updateLocation(Long id, AssetLocationCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset location payload is required");
        }
        AssetLocation location = requireLocation(id);
        applyLocation(location, command, id);
        return locationRepository.save(location);
    }

    @Override
    public void deleteLocation(Long id) {
        AssetLocation location = requireLocation(id);
        if (assetRepository.existsByLocationId(id)) {
            throw new InvalidRequestException(
                    "Asset location cannot be deleted because it is assigned to one or more assets");
        }
        deleteSafely(() -> locationRepository.delete(location), "Asset location");
    }

    private void applyClassification(AssetClassification classification,
                                     ClassificationCommand command,
                                     Long currentId) {
        String code = trimToNull(command.code());
        if (code != null) {
            ensureCodeAvailable(classificationRepository.findByCodeIgnoreCase(code),
                    code, currentId, "Classification");
        }
        classification.setCode(code);
        classification.setClassification(requiredText(command.classification(), "Classification name"));
        classification.setNotes(trimToNull(command.notes()));
    }

    private void applyCategory(AssetCategory category, CategoryCommand command, Long currentId) {
        String code = trimToNull(command.code());
        if (code != null) {
            ensureCodeAvailable(categoryRepository.findByCodeIgnoreCase(code),
                    code, currentId, "Category");
        }
        category.setCode(code);
        category.setCategory(requiredText(command.category(), "Category name"));
        category.setNotes(trimToNull(command.notes()));
    }

    private void applyType(AssetType type, AssetTypeCommand command, Long currentId) {
        if (command.categoryId() == null) {
            throw new InvalidRequestException("Asset category is required");
        }
        AssetCategory category = categoryRepository.findById(command.categoryId())
                .filter(existing -> !existing.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset category not found with id: " + command.categoryId()));
        String code = trimToNull(command.code());
        if (code != null) {
            ensureCodeAvailable(typeRepository.findByCodeIgnoreCase(code), code, currentId, "Asset type");
        }
        type.setCategory(category);
        type.setCode(code);
        type.setTypeName(requiredText(command.typeName(), "Asset type name"));
        type.setNotes(trimToNull(command.notes()));
    }

    private void applyGroup(AssetGroup group, AssetGroupCommand command, Long currentId) {
        if (command.typeId() == null) {
            throw new InvalidRequestException("Asset type is required");
        }
        AssetType type = typeRepository.findById(command.typeId())
                .filter(existing -> !existing.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset type not found with id: " + command.typeId()));
        String code = trimToNull(command.code());
        if (code != null) {
            ensureCodeAvailable(groupRepository.findByCodeIgnoreCase(code), code, currentId, "Asset group");
        }
        group.setType(type);
        group.setCode(code);
        group.setGroupName(requiredText(command.groupName(), "Asset group name"));
        group.setNotes(trimToNull(command.notes()));
    }

    private void applyLocation(AssetLocation location, AssetLocationCommand command, Long currentId) {
        String code = trimToNull(command.code());
        if (code != null) {
            ensureCodeAvailable(locationRepository.findByCodeIgnoreCase(code),
                    code, currentId, "Asset location");
        }
        location.setCode(code);
        location.setLocationName(requiredText(command.locationName(), "Asset location name"));
        location.setArea(trimToNull(command.area()));
        location.setNotes(trimToNull(command.notes()));
        if (command.campusId() != null) {
            Campus campus = campusRepository.findById(command.campusId())
                    .filter(found -> !found.isDeleted())
                    .orElseThrow(() -> new RecordNotFoundException(
                            "Campus not found with id: " + command.campusId()));
            location.setCampus(campus);
        } else {
            location.setCampus(null);
        }
    }

    private AssetClassification requireClassification(Long id) {
        AssetClassification classification = classificationRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset classification not found with id: " + id));
        if (classification.isDeleted()) {
            throw new RecordNotFoundException("Asset classification not found with id: " + id);
        }
        return classification;
    }

    private AssetCategory requireCategory(Long id) {
        AssetCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset category not found with id: " + id));
        if (category.isDeleted()) {
            throw new RecordNotFoundException("Asset category not found with id: " + id);
        }
        return category;
    }

    private AssetType requireType(Long id) {
        AssetType type = typeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Asset type not found with id: " + id));
        if (type.isDeleted()) {
            throw new RecordNotFoundException("Asset type not found with id: " + id);
        }
        return type;
    }

    private AssetGroup requireGroup(Long id) {
        AssetGroup group = groupRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Asset group not found with id: " + id));
        if (group.isDeleted()) {
            throw new RecordNotFoundException("Asset group not found with id: " + id);
        }
        return group;
    }

    private AssetLocation requireLocation(Long id) {
        AssetLocation location = locationRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset location not found with id: " + id));
        if (location.isDeleted()) {
            throw new RecordNotFoundException("Asset location not found with id: " + id);
        }
        return location;
    }

    private void ensureCodeAvailable(Optional<? extends BaseEntity> existing,
                                     String code,
                                     Long currentId,
                                     String label) {
        existing.filter(entity -> !entity.getId().equals(currentId)).ifPresent(entity -> {
            throw new InvalidRequestException(label + " code " + code + " already exists");
        });
    }

    private void deleteSafely(Runnable deleteAction, String label) {
        try {
            deleteAction.run();
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException(label + " cannot be deleted because it is in use");
        }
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
}
