package com.edupack.assetmanagement.services.serviceImpl;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.Model.AssetClassification;
import com.edupack.assetmanagement.Model.AssetDisposal;
import com.edupack.assetmanagement.Model.AssetGroup;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.assetmanagement.Model.AssetMaintenance;
import com.edupack.assetmanagement.Model.AssetType;
import com.edupack.assetmanagement.Repositories.AssetClassificationRepository;
import com.edupack.assetmanagement.Repositories.AssetDisposalRepository;
import com.edupack.assetmanagement.Repositories.AssetGroupRepository;
import com.edupack.assetmanagement.Repositories.AssetLocationRepository;
import com.edupack.assetmanagement.Repositories.AssetMaintenanceRepository;
import com.edupack.assetmanagement.Repositories.AssetRepository;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.CreateAssetCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.MaintainAssetCommand;
import com.edupack.assetmanagement.services.commands.UpdateAssetCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class AssetServiceImpl implements AssetService {

    public static final String STATUS_WORKING = "WORKING";
    public static final String STATUS_FAULT = "FAULT";
    public static final String STATUS_DISPOSED = "DISPOSED";

    private static final String CONDITION_NON_FUNCTIONAL = "non-functional";
    private static final Set<String> VALID_STATUSES =
            Set.of(STATUS_WORKING, STATUS_FAULT, STATUS_DISPOSED);

    private final AssetRepository assetRepository;
    private final AssetClassificationRepository classificationRepository;
    private final AssetGroupRepository groupRepository;
    private final AssetLocationRepository locationRepository;
    private final AssetMaintenanceRepository maintenanceRepository;
    private final AssetDisposalRepository disposalRepository;

    @Override
    public Asset register(CreateAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Asset payload is required");
        }
        String assetName = requiredText(command.assetName(), "Asset name");
        AssetClassification classification = requireClassification(command.classificationId());
        AssetGroup group = requireGroup(command.groupId());
        AssetLocation location = requireLocation(command.locationId());
        validateHierarchy(group);

        String classificationCode = requireCode(classification.getCode(), "Classification");
        String groupCode = requireCode(group.getCode(), "Asset group");
        String locationCode = requireCode(location.getCode(), "Asset location");

        String serialNumber = trimToNull(command.serialNumber());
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

        Asset asset = new Asset();
        asset.setAssetNumber(assetNumber);
        asset.setAssetName(assetName);
        asset.setSerialNumber(serialNumber);
        asset.setClassification(classification);
        asset.setGroup(group);
        asset.setLocation(location);
        String condition = trimToNull(command.condition());
        asset.setCondition(condition);
        asset.setManufacturer(trimToNull(command.manufacturer()));
        asset.setModel(trimToNull(command.model()));
        asset.setValue(command.value());
        asset.setDatePurchased(command.datePurchased());
        asset.setStatus(isNonFunctional(condition) ? STATUS_FAULT : STATUS_WORKING);
        asset.setNotes(trimToNull(command.notes()));

        try {
            return assetRepository.save(asset);
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException("Asset could not be registered: "
                    + ex.getMostSpecificCause().getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Asset> list(Pageable pageable,
                            String search,
                            String status,
                            Long locationId,
                            Long groupId) {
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
            asset.setLocation(requireLocation(command.locationId()));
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
            asset.setValue(command.value());
        }
        if (command.datePurchased() != null) {
            asset.setDatePurchased(command.datePurchased());
        }
        if (command.notes() != null) {
            asset.setNotes(trimToNull(command.notes()));
        }
        if (StringUtils.hasText(command.status())) {
            String status = command.status().trim().toUpperCase(Locale.ROOT);
            if (!VALID_STATUSES.contains(status)) {
                throw new InvalidRequestException("Invalid asset status: " + command.status());
            }
            asset.setStatus(status);
        }

        try {
            return assetRepository.save(asset);
        } catch (DataIntegrityViolationException ex) {
            throw new InvalidRequestException("Asset could not be updated: "
                    + ex.getMostSpecificCause().getMessage());
        }
    }

    @Override
    public AssetMaintenance maintain(Long assetId, MaintainAssetCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Maintenance payload is required");
        }
        Asset asset = requireAsset(assetId);
        if (STATUS_DISPOSED.equalsIgnoreCase(asset.getStatus())) {
            throw new InvalidRequestException("A disposed asset cannot be maintained");
        }

        if (command.condition() != null) {
            asset.setCondition(trimToNull(command.condition()));
        }

        AssetMaintenance maintenance = new AssetMaintenance();
        maintenance.setAsset(asset);
        maintenance.setType(trimToNull(command.type()));
        maintenance.setNotes(trimToNull(command.notes()));
        maintenance.setDateMaintained(command.dateMaintained());
        maintenance.setMaintainedBy(trimToNull(command.maintainedBy()));
        maintenance.setCost(command.cost());
        AssetMaintenance saved = maintenanceRepository.save(maintenance);

        if (isNonFunctional(asset.getCondition()) || isNonFunctional(command.condition())) {
            asset.setStatus(STATUS_FAULT);
        }
        assetRepository.save(asset);
        return saved;
    }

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

        AssetDisposal disposal = new AssetDisposal();
        disposal.setAsset(asset);
        disposal.setDateDisposed(command.dateDisposed());
        disposal.setDisposalType(trimToNull(command.disposalType()));
        disposal.setReason(trimToNull(command.reason()));
        disposal.setDisposer(trimToNull(command.disposer()));
        disposal.setPermissionPath(trimToNull(command.permissionPath()));
        AssetDisposal saved = disposalRepository.save(disposal);

        asset.setStatus(STATUS_DISPOSED);
        assetRepository.save(asset);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetMaintenance> listMaintenance(Long assetId) {
        requireAsset(assetId);
        return maintenanceRepository.findByAssetIdOrderByDateMaintainedDescIdDesc(assetId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssetDisposal> listDisposals(Pageable pageable) {
        return disposalRepository.findByDeletedFalse(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        return new DashboardStats(
                assetRepository.countByStatusAndDeletedFalse(STATUS_WORKING),
                assetRepository.countByStatusAndDeletedFalse(STATUS_FAULT),
                assetRepository.countByStatusAndDeletedFalse(STATUS_DISPOSED),
                maintenanceRepository.countByDeletedFalse(),
                disposalRepository.countByDeletedFalse());
    }

    private Asset requireAsset(Long id) {
        return assetRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RecordNotFoundException("Asset not found with id: " + id));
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
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset group not found with id: " + id));
    }

    private AssetLocation requireLocation(Long id) {
        if (id == null) {
            throw new InvalidRequestException("Asset location is required");
        }
        return locationRepository.findById(id)
                .filter(location -> !location.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Asset location not found with id: " + id));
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
}
