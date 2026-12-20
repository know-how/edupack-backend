package com.edupack.propertymanagement.services.serviceImpl;

import com.edupack.assetmanagement.Model.Asset;
import com.edupack.assetmanagement.services.AssetService;
import com.edupack.assetmanagement.services.commands.CommissionAssetCommand;
import com.edupack.assetmanagement.services.commands.CreateAssetTransferCommand;
import com.edupack.assetmanagement.services.commands.DisposeAssetCommand;
import com.edupack.assetmanagement.services.commands.RegisterPropertyAssetCommand;
import com.edupack.assetmanagement.services.commands.UpdateAssetCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.propertymanagement.Model.PropertyComponent;
import com.edupack.propertymanagement.Model.PropertyConnection;
import com.edupack.propertymanagement.Model.PropertyDependant;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.propertymanagement.Model.PropertyDisconnection;
import com.edupack.propertymanagement.Model.PropertyDocument;
import com.edupack.propertymanagement.Model.PropertyOwnership;
import com.edupack.propertymanagement.Model.PropertyServiceType;
import com.edupack.propertymanagement.Repositories.PropertyComponentRepository;
import com.edupack.propertymanagement.Repositories.PropertyConnectionRepository;
import com.edupack.propertymanagement.Repositories.PropertyDependantRepository;
import com.edupack.propertymanagement.Repositories.PropertyDetailRepository;
import com.edupack.propertymanagement.Repositories.PropertyDisconnectionRepository;
import com.edupack.propertymanagement.Repositories.PropertyDocumentRepository;
import com.edupack.propertymanagement.Repositories.PropertyOwnershipRepository;
import com.edupack.propertymanagement.Repositories.PropertyServiceTypeRepository;
import com.edupack.propertymanagement.services.PropertyManagementService;
import com.edupack.propertymanagement.services.commands.CommissionPropertyCommand;
import com.edupack.propertymanagement.services.commands.CreatePropertyCommand;
import com.edupack.propertymanagement.services.commands.DependantCommand;
import com.edupack.propertymanagement.services.commands.DisconnectionCommand;
import com.edupack.propertymanagement.services.commands.DocumentCommand;
import com.edupack.propertymanagement.services.commands.OwnershipChangeCommand;
import com.edupack.propertymanagement.services.commands.PropertyComponentCommand;
import com.edupack.propertymanagement.services.commands.ReconnectionCommand;
import com.edupack.propertymanagement.services.commands.UpdatePropertyCommand;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class PropertyManagementServiceImpl implements PropertyManagementService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_RESOLVED = "RESOLVED";
    private static final String SYSTEM_ACTOR = "system";

    private final PropertyDetailRepository propertyDetailRepository;
    private final PropertyDependantRepository propertyDependantRepository;
    private final PropertyOwnershipRepository propertyOwnershipRepository;
    private final PropertyDisconnectionRepository propertyDisconnectionRepository;
    private final PropertyConnectionRepository propertyConnectionRepository;
    private final PropertyDocumentRepository propertyDocumentRepository;
    private final PropertyServiceTypeRepository propertyServiceTypeRepository;
    private final PropertyComponentRepository propertyComponentRepository;
    private final AssetService assetService;

    @Override
    @Transactional(readOnly = true)
    public Page<PropertyDetail> findAll(Pageable pageable, String searchQuery) {
        Specification<PropertyDetail> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));
            if (StringUtils.hasText(searchQuery)) {
                String like = "%" + searchQuery.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("accountNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("fileNumber")), like),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("houseNumber")), like)
                ));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        Page<PropertyDetail> page = propertyDetailRepository.findAll(specification, pageable);
        page.getContent().forEach(this::enrich);
        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyDetail findById(Long id) {
        return enrich(requireProperty(id));
    }

    @Override
    public PropertyDetail create(CreatePropertyCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Property payload is required");
        }
        String accountNumber = requiredText(command.accountNumber(), "Account number");
        if (propertyDetailRepository.existsByAccountNumberIgnoreCase(accountNumber)) {
            throw new InvalidRequestException(
                    "A property with account number " + accountNumber + " already exists");
        }

        String fileNumber = accountNumber;
        String fileBarcode = "PRD" + accountNumber;
        if (propertyDetailRepository.existsByFileNumberIgnoreCase(fileNumber)) {
            throw new InvalidRequestException(
                    "A property with file number " + fileNumber + " already exists");
        }
        if (propertyDetailRepository.existsByFileBarcodeIgnoreCase(fileBarcode)) {
            throw new InvalidRequestException(
                    "A property with file barcode " + fileBarcode + " already exists");
        }

        PropertyDetail property = new PropertyDetail();
        property.setAccountNumber(accountNumber);
        property.setOwnershipType(trimToNull(command.ownershipType()));
        property.setMeterStatus(trimToNull(command.meterStatus()));
        property.setFileNumber(fileNumber);
        property.setFileBarcode(fileBarcode);
        String propertyType = normalizePropertyType(command.propertyType());
        property.setPropertyType(propertyType);
        property.setStatus(Boolean.TRUE.equals(command.underConstruction())
                ? PropertyDetail.STATUS_UNDER_CONSTRUCTION : PropertyDetail.STATUS_IN_USE);
        property.setCampusId(command.campusId());
        property.setLocationId(command.locationId());
        property.setCostCenterId(command.costCenterId());
        property.setDepartmentId(command.departmentId());
        property.setFundSource(trimUpper(command.fundSource()));
        property = propertyDetailRepository.saveAndFlush(property);

        LocalDate acquisitionDate = command.acquisitionDate() != null
                ? command.acquisitionDate() : LocalDate.now();
        boolean underConstruction = Boolean.TRUE.equals(command.underConstruction());
        boolean capitalize = command.capitalize() != null
                ? command.capitalize()
                : (command.acquisitionCost() != null && command.acquisitionCost().signum() > 0) || underConstruction;
        Asset asset = assetService.registerFromProperty(new RegisterPropertyAssetCommand(
                accountNumber,
                propertyType,
                propertyAssetName(property),
                acquisitionDate,
                command.acquisitionCost(),
                command.campusId(),
                command.locationId(),
                command.costCenterId(),
                command.departmentId(),
                command.fundSource(),
                command.custodian(),
                command.usefulLifeMonths(),
                command.residualValue(),
                command.depreciationMethod(),
                underConstruction,
                capitalize,
                command.budgetId(),
                command.creditAccountNumber(),
                command.fiscalYearId(),
                null,
                null));
        mirrorAsset(property, asset);
        return enrich(propertyDetailRepository.save(property));
    }

    @Override
    public PropertyDetail update(Long id, UpdatePropertyCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Property update payload is required");
        }
        PropertyDetail property = requireProperty(id);
        String requestedType = command.propertyType() == null
                ? property.getPropertyType() : normalizePropertyType(command.propertyType());
        if (property.getAssetId() != null && !requestedType.equalsIgnoreCase(property.getPropertyType())) {
            throw new InvalidRequestException(
                    "Property type controls the fixed-asset classification and cannot be changed once linked");
        }

        Asset linkedAsset = linkedAsset(property);
        boolean hasOwnershipUpdate = command.campusId() != null || command.locationId() != null
                || command.costCenterId() != null || command.departmentId() != null
                || command.fundSource() != null;

        if (linkedAsset == null && property.getAssetId() == null
                && (hasOwnershipUpdate || command.propertyValue() != null)) {
            Asset asset = assetService.registerFromProperty(new RegisterPropertyAssetCommand(
                    property.getAccountNumber(),
                    property.getPropertyType(),
                    propertyAssetName(property),
                    command.establishmentYear() != null
                            ? LocalDate.of(command.establishmentYear(), 1, 1) : LocalDate.now(),
                    command.propertyValue(),
                    command.campusId() != null ? command.campusId() : property.getCampusId(),
                    command.locationId() != null ? command.locationId() : property.getLocationId(),
                    command.costCenterId() != null ? command.costCenterId() : property.getCostCenterId(),
                    command.departmentId() != null ? command.departmentId() : property.getDepartmentId(),
                    command.fundSource() != null ? trimUpper(command.fundSource()) : property.getFundSource(),
                    null, null, null, null, false,
                    command.propertyValue() != null && command.propertyValue().signum() > 0,
                    null, null, null, null, null));
            mirrorAsset(property, asset);
            linkedAsset = asset;
        } else if (linkedAsset != null && !isDisposed(linkedAsset) && hasOwnershipUpdate) {
            requestTransferIfChanged(property, linkedAsset, command);
        }

        property.setHouseNumber(trimToNull(command.houseNumber()));
        property.setStandNumber(trimToNull(command.standNumber()));
        property.setStandSize(command.standSize());
        property.setEstablishmentYear(command.establishmentYear());
        property.setPropertyValue(command.propertyValue());
        property.setOwnershipType(trimToNull(command.ownershipType()));
        property.setLatitude(command.latitude());
        property.setLongitude(command.longitude());
        property.setWaterConnection(command.waterConnection());
        property.setSewerConnection(command.sewerConnection());
        property.setMeterNumber(command.meterNumber());
        property.setMeterStatus(trimToNull(command.meterStatus()));
        if (property.getAssetId() == null) {
            if (command.campusId() != null) {
                property.setCampusId(command.campusId());
            }
            if (command.locationId() != null) {
                property.setLocationId(command.locationId());
            }
            if (command.costCenterId() != null) {
                property.setCostCenterId(command.costCenterId());
            }
            if (command.departmentId() != null) {
                property.setDepartmentId(command.departmentId());
            }
            if (command.fundSource() != null) {
                property.setFundSource(trimUpper(command.fundSource()));
            }
        }

        if (linkedAsset != null && !isDisposed(linkedAsset)) {
            propertyDetailRepository.save(property);
            syncAssetName(property, linkedAsset, command.propertyValue());
        }
        return enrich(propertyDetailRepository.save(property));
    }

    @Override
    public void softDelete(Long id) {
        PropertyDetail property = requireProperty(id);
        List<PropertyComponent> components = propertyComponentRepository
                .findByPropertyIdAndDeletedFalseOrderByIdAsc(id);
        if (!components.isEmpty()) {
            throw new InvalidRequestException("Property " + property.getAccountNumber()
                    + " cannot be deleted because it has " + components.size()
                    + " active asset component(s); remove components first");
        }
        boolean activeDisconnection = propertyDisconnectionRepository.findByPropertyIdOrderByIdDesc(id).stream()
                .anyMatch(d -> d != null && !d.isDeleted() && STATUS_ACTIVE.equalsIgnoreCase(d.getStatus()));
        if (activeDisconnection) {
            throw new InvalidRequestException("Property " + property.getAccountNumber()
                    + " cannot be deleted while a service disconnection is ACTIVE; reconnect or resolve it first");
        }
        Asset asset = linkedAsset(property);
        if (asset != null && !isDisposed(asset)) {
            assetService.dispose(asset.getId(), new DisposeAssetCommand(
                    LocalDate.now(), "PROPERTY_DISPOSAL",
                    "Property record deleted", SYSTEM_ACTOR, null,
                    BigDecimal.ZERO, null, null, null));
        }
        property.setStatus(PropertyDetail.STATUS_DISPOSED);
        property.setDeleted(true);
        property.setActive(false);
        propertyDetailRepository.save(property);
    }

    // ---- Components (1 property -> N fixed-asset components) -------------------

    @Override
    @Transactional(readOnly = true)
    public List<PropertyComponent> listComponents(Long propertyId) {
        requireProperty(propertyId);
        List<PropertyComponent> components = propertyComponentRepository
                .findByPropertyIdAndDeletedFalseOrderByIdAsc(propertyId);
        components.forEach(this::enrichComponent);
        return components;
    }

    @Override
    public PropertyComponent addComponent(Long propertyId, PropertyComponentCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Component payload is required");
        }
        PropertyDetail property = requireProperty(propertyId);
        if (property.getAssetId() == null) {
            throw new InvalidRequestException(
                    "The property is not linked to a fixed-asset record yet; update the property financial details first");
        }
        Asset parent = assetService.get(property.getAssetId());
        if (isDisposed(parent)) {
            throw new InvalidRequestException("Cannot add a component to a disposed property asset");
        }
        String componentName = requiredText(command.componentName(), "Component name");
        boolean capitalize = command.capitalize() != null
                ? command.capitalize()
                : command.acquisitionCost() != null && command.acquisitionCost().signum() > 0;
        Asset componentAsset = assetService.registerFromProperty(new RegisterPropertyAssetCommand(
                property.getAccountNumber(),
                property.getPropertyType(),
                parent.getAssetName() + " - " + componentName,
                command.acquisitionDate() != null ? command.acquisitionDate() : LocalDate.now(),
                command.acquisitionCost(),
                null, null, null, null, null, null,
                command.usefulLifeMonths(),
                command.residualValue(),
                command.depreciationMethod(),
                false,
                capitalize,
                command.budgetId(),
                command.creditAccountNumber(),
                command.fiscalYearId(),
                parent.getId(),
                command.notes()));
        PropertyComponent component = new PropertyComponent();
        component.setProperty(property);
        component.setAssetId(componentAsset.getId());
        component.setComponentName(componentName);
        component.setComponentType(trimToNull(command.componentType()));
        component.setNotes(trimToNull(command.notes()));
        component = propertyComponentRepository.save(component);
        component.setAssetNumber(componentAsset.getAssetNumber());
        component.setAssetStatus(componentAsset.getStatus());
        return component;
    }

    @Override
    public void removeComponent(Long componentId) {
        PropertyComponent component = propertyComponentRepository.findByIdAndDeletedFalse(componentId)
                .orElseThrow(() -> new RecordNotFoundException("Property component not found: " + componentId));
        if (component.getAssetId() != null) {
            try {
                Asset asset = assetService.get(component.getAssetId());
                if (!isDisposed(asset)) {
                    assetService.dispose(asset.getId(), new DisposeAssetCommand(
                            LocalDate.now(), "COMPONENT_DERECOGNITION",
                            "Component " + component.getComponentName() + " removed from property",
                            SYSTEM_ACTOR, null, BigDecimal.ZERO, null, null, null));
                }
            } catch (RecordNotFoundException ignored) {
                // Asset already gone.
            }
        }
        component.setDeleted(true);
        component.setActive(false);
        propertyComponentRepository.save(component);
    }

    @Override
    public PropertyDetail commission(Long propertyId, CommissionPropertyCommand command) {
        PropertyDetail property = requireProperty(propertyId);
        if (property.getAssetId() == null) {
            throw new InvalidRequestException("Property is not linked to a fixed-asset record");
        }
        assetService.commissionAsset(property.getAssetId(), new CommissionAssetCommand(
                command == null ? null : command.commissionDate(),
                command == null ? null : command.inServiceDate(),
                command == null ? null : command.usefulLifeMonths(),
                command == null ? null : command.residualValue(),
                command == null ? null : command.depreciationMethod(),
                command == null ? null : command.fiscalYearId()));
        property.setStatus(PropertyDetail.STATUS_IN_USE);
        return enrich(propertyDetailRepository.save(property));
    }

    // ---- Dependants / ownership / disconnections / documents ------------------

    @Override
    @Transactional(readOnly = true)
    public List<PropertyDependant> listDependants(Long propertyId) {
        requireProperty(propertyId);
        return propertyDependantRepository.findByPropertyIdOrderByIdAsc(propertyId);
    }

    @Override
    public PropertyDependant addDependant(Long propertyId, DependantCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Dependant payload is required");
        }
        PropertyDetail property = requireProperty(propertyId);
        PropertyDependant dependant = new PropertyDependant();
        dependant.setProperty(property);
        dependant.setFullName(requiredText(command.fullName(), "Dependant full name"));
        dependant.setGender(trimToNull(command.gender()));
        dependant.setNationalId(trimToNull(command.nationalId()));
        dependant.setRelationship(trimToNull(command.relationship()));
        return propertyDependantRepository.save(dependant);
    }

    @Override
    public void removeDependant(Long dependantId) {
        PropertyDependant dependant = propertyDependantRepository.findById(dependantId)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Property dependant not found with id: " + dependantId));
        propertyDependantRepository.delete(dependant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyOwnership> listOwnership(Long propertyId) {
        requireProperty(propertyId);
        return propertyOwnershipRepository.findByPropertyIdOrderByIdDesc(propertyId);
    }

    @Override
    public PropertyOwnership changeOwnership(Long propertyId, OwnershipChangeCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Ownership change payload is required");
        }
        if (command.cessionNumber() == null) {
            throw new InvalidRequestException("Cession number is required");
        }
        PropertyDetail property = requireProperty(propertyId);
        if (propertyOwnershipRepository.existsByCessionNumber(command.cessionNumber())) {
            throw new InvalidRequestException(
                    "A cession with number " + command.cessionNumber() + " already exists");
        }

        PropertyOwnership ownership = new PropertyOwnership();
        ownership.setProperty(property);
        ownership.setCessionNumber(command.cessionNumber());
        ownership.setCessionDate(command.cessionDate());
        ownership.setNatureOfChange(trimToNull(command.natureOfChange()));
        ownership.setNewOwner(trimToNull(command.newOwner()));
        ownership.setPreviousOwnerName(trimToNull(command.previousOwnerName()));
        ownership.setPreviousOwnerId(trimToNull(command.previousOwnerId()));
        ownership.setPreviousOwnerContact(trimToNull(command.previousOwnerContact()));
        ownership.setYearOfPurchase(command.yearOfPurchase());
        ownership.setYearSold(command.yearSold());
        ownership.setPostedBy(SYSTEM_ACTOR);
        ownership = propertyOwnershipRepository.saveAndFlush(ownership);

        Asset asset = linkedAsset(property);
        if (asset != null && !isDisposed(asset)) {
            if (Boolean.TRUE.equals(command.dispose())) {
                LocalDate saleDate = command.cessionDate() != null ? command.cessionDate()
                        : (command.effectiveDate() != null ? command.effectiveDate() : LocalDate.now());
                String disposalType = StringUtils.hasText(command.natureOfChange())
                        ? command.natureOfChange().trim().toUpperCase(Locale.ROOT) : "OWNERSHIP_CHANGE";
                assetService.dispose(asset.getId(), new DisposeAssetCommand(
                        saleDate,
                        disposalType,
                        "Ownership change cession #" + command.cessionNumber(),
                        StringUtils.hasText(command.newOwner()) ? command.newOwner().trim() : SYSTEM_ACTOR,
                        null,
                        command.saleProceeds(),
                        StringUtils.hasText(command.buyer()) ? command.buyer().trim() : command.newOwner(),
                        null,
                        null));
                property.setStatus(PropertyDetail.STATUS_DISPOSED);
                propertyDetailRepository.save(property);
            } else if (hasDimensionChange(property, asset, command)) {
                Long targetCampus = command.toCampusId() != null
                        ? command.toCampusId()
                        : (property.getCampusId() != null ? property.getCampusId()
                            : (asset.getCampus() != null ? asset.getCampus().getId() : null));
                if (targetCampus == null) {
                    throw new InvalidRequestException("A destination campus is required for a property ownership transfer");
                }
                LocalDate effective = command.effectiveDate() != null
                        ? command.effectiveDate() : LocalDate.now().plusDays(1);
                assetService.requestTransfer(asset.getId(), new CreateAssetTransferCommand(
                        targetCampus,
                        command.toLocationId(),
                        command.toCostCenterId(),
                        null,
                        command.toFundSource() != null ? trimUpper(command.toFundSource()) : null,
                        StringUtils.hasText(command.natureOfChange())
                                ? command.natureOfChange().trim()
                                : "Property ownership change cession #" + command.cessionNumber(),
                        LocalDate.now(),
                        "Property Management",
                        effective,
                        command.fundingClearanceReference(),
                        null,
                        null));
            }
        }
        return ownership;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyDisconnection> listDisconnections(Long propertyId) {
        requireProperty(propertyId);
        return propertyDisconnectionRepository.findByPropertyIdOrderByIdDesc(propertyId);
    }

    @Override
    public PropertyDisconnection disconnect(Long propertyId, DisconnectionCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Disconnection payload is required");
        }
        PropertyDetail property = requireProperty(propertyId);
        PropertyDisconnection disconnection = new PropertyDisconnection();
        disconnection.setProperty(property);
        disconnection.setDisconnectionDate(command.disconnectionDate());
        disconnection.setReason(trimToNull(command.reason()));
        disconnection.setServiceType(trimToNull(command.serviceType()));
        disconnection.setReconnectionCondition(trimToNull(command.reconnectionCondition()));
        disconnection.setStatus(STATUS_ACTIVE);
        disconnection.setEnteredBy(SYSTEM_ACTOR);
        return propertyDisconnectionRepository.save(disconnection);
    }

    @Override
    public PropertyConnection reconnect(Long disconnectionId, ReconnectionCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Reconnection payload is required");
        }
        PropertyDisconnection disconnection = propertyDisconnectionRepository.findById(disconnectionId)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Property disconnection not found with id: " + disconnectionId));
        if (disconnection.isDeleted()) {
            throw new RecordNotFoundException(
                    "Property disconnection not found with id: " + disconnectionId);
        }
        if (STATUS_RESOLVED.equalsIgnoreCase(disconnection.getStatus())) {
            throw new InvalidRequestException("This disconnection has already been resolved");
        }

        PropertyConnection connection = new PropertyConnection();
        connection.setDisconnection(disconnection);
        connection.setReconnectionDate(command.reconnectionDate());
        connection.setNotes(trimToNull(command.notes()));
        connection.setAuthorisationProof(trimToNull(command.authorisationProof()));
        connection.setEnteredBy(SYSTEM_ACTOR);
        PropertyConnection saved = propertyConnectionRepository.save(connection);

        disconnection.setStatus(STATUS_RESOLVED);
        propertyDisconnectionRepository.save(disconnection);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyDocument> listDocuments(Long propertyId) {
        requireProperty(propertyId);
        return propertyDocumentRepository.findByPropertyIdOrderByIdDesc(propertyId).stream()
                .filter(document -> !document.isDeleted())
                .toList();
    }

    @Override
    public PropertyDocument addDocument(Long propertyId, DocumentCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Document payload is required");
        }
        PropertyDetail property = requireProperty(propertyId);
        PropertyDocument document = new PropertyDocument();
        document.setProperty(property);
        document.setName(requiredText(command.name(), "Document name"));
        document.setDescription(trimToNull(command.description()));
        document.setPath(requiredText(command.path(), "Document path"));
        return propertyDocumentRepository.save(document);
    }

    @Override
    public void removeDocument(Long documentId) {
        PropertyDocument document = propertyDocumentRepository.findById(documentId)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Property document not found with id: " + documentId));
        if (document.isDeleted()) {
            return;
        }
        document.setDeleted(true);
        document.setActive(false);
        propertyDocumentRepository.save(document);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyServiceType> listServiceTypes() {
        return propertyServiceTypeRepository.findByDeletedFalseOrderByNameAsc();
    }

    @Override
    public PropertyServiceType createServiceType(String name) {
        String cleanName = requiredText(name, "Service type name");
        propertyServiceTypeRepository.findByNameIgnoreCase(cleanName).ifPresent(existing -> {
            throw new InvalidRequestException("Service type " + cleanName + " already exists");
        });
        PropertyServiceType serviceType = new PropertyServiceType();
        serviceType.setName(cleanName);
        return propertyServiceTypeRepository.save(serviceType);
    }

    @Override
    public PropertyServiceType updateServiceType(Long id, String name) {
        PropertyServiceType serviceType = requireServiceType(id);
        String cleanName = requiredText(name, "Service type name");
        propertyServiceTypeRepository.findByNameIgnoreCase(cleanName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("Service type " + cleanName + " already exists");
                });
        serviceType.setName(cleanName);
        return propertyServiceTypeRepository.save(serviceType);
    }

    @Override
    public void deleteServiceType(Long id) {
        PropertyServiceType serviceType = requireServiceType(id);
        serviceType.setDeleted(true);
        serviceType.setActive(false);
        propertyServiceTypeRepository.save(serviceType);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        return new DashboardStats(
                propertyDetailRepository.countByDeletedFalse(),
                propertyDisconnectionRepository.countByStatusAndDeletedFalse(STATUS_ACTIVE),
                propertyDocumentRepository.countByDeletedFalse());
    }

    // ---- Asset linkage helpers --------------------------------------------------

    private boolean requestTransferIfChanged(PropertyDetail property, Asset asset, UpdatePropertyCommand command) {
        Long currentCampus = property.getCampusId() != null ? property.getCampusId()
                : (asset.getCampus() != null ? asset.getCampus().getId() : null);
        Long currentLocation = property.getLocationId() != null ? property.getLocationId()
                : (asset.getLocation() != null ? asset.getLocation().getId() : null);
        Long currentCostCenter = property.getCostCenterId() != null ? property.getCostCenterId()
                : (asset.getCostCenter() != null ? asset.getCostCenter().getId() : null);
        Long currentDepartment = property.getDepartmentId() != null ? property.getDepartmentId() : asset.getDepartmentId();
        String currentFund = StringUtils.hasText(property.getFundSource())
                ? property.getFundSource() : asset.getFundSource();

        boolean campusChanged = command.campusId() != null && !Objects.equals(command.campusId(), currentCampus);
        boolean locationChanged = command.locationId() != null && !Objects.equals(command.locationId(), currentLocation);
        boolean costCenterChanged = command.costCenterId() != null && !Objects.equals(command.costCenterId(), currentCostCenter);
        boolean departmentChanged = command.departmentId() != null && !Objects.equals(command.departmentId(), currentDepartment);
        boolean fundChanged = command.fundSource() != null
                && !Objects.equals(trimUpper(command.fundSource()), trimUpper(currentFund));
        if (!campusChanged && !locationChanged && !costCenterChanged && !departmentChanged && !fundChanged) {
            return false;
        }
        Long targetCampus = command.campusId() != null ? command.campusId() : currentCampus;
        if (targetCampus == null) {
            throw new InvalidRequestException("Select a destination campus to transfer the property");
        }
        assetService.requestTransfer(asset.getId(), new CreateAssetTransferCommand(
                targetCampus,
                locationChanged ? command.locationId() : null,
                costCenterChanged ? command.costCenterId() : null,
                departmentChanged ? command.departmentId() : null,
                fundChanged ? trimUpper(command.fundSource()) : null,
                StringUtils.hasText(command.transferReason())
                        ? command.transferReason().trim()
                        : "Property ownership / location change: " + property.getAccountNumber(),
                LocalDate.now(),
                StringUtils.hasText(command.requestedBy()) ? command.requestedBy().trim() : "Property Management",
                command.transferEffectiveDate() != null ? command.transferEffectiveDate() : LocalDate.now().plusDays(1),
                command.fundingClearanceReference(),
                null,
                null));
        return true;
    }

    private boolean hasDimensionChange(PropertyDetail property, Asset asset, OwnershipChangeCommand command) {
        Long currentCampus = property.getCampusId() != null ? property.getCampusId()
                : (asset.getCampus() != null ? asset.getCampus().getId() : null);
        Long currentLocation = property.getLocationId() != null ? property.getLocationId()
                : (asset.getLocation() != null ? asset.getLocation().getId() : null);
        Long currentCostCenter = property.getCostCenterId() != null ? property.getCostCenterId()
                : (asset.getCostCenter() != null ? asset.getCostCenter().getId() : null);
        String currentFund = StringUtils.hasText(property.getFundSource())
                ? property.getFundSource() : asset.getFundSource();
        return (command.toCampusId() != null && !Objects.equals(command.toCampusId(), currentCampus))
                || (command.toLocationId() != null && !Objects.equals(command.toLocationId(), currentLocation))
                || (command.toCostCenterId() != null && !Objects.equals(command.toCostCenterId(), currentCostCenter))
                || (command.toFundSource() != null && !Objects.equals(trimUpper(command.toFundSource()), trimUpper(currentFund)));
    }

    private void syncAssetName(PropertyDetail property, Asset asset, BigDecimal propertyValue) {
        String assetName = propertyAssetName(property);
        BigDecimal valueForUpdate = null;
        if (propertyValue != null && !Boolean.TRUE.equals(asset.getCapitalized())) {
            valueForUpdate = propertyValue;
        }
        assetService.update(asset.getId(), new UpdateAssetCommand(
                assetName, null, null, null, null, null, null, null,
                valueForUpdate, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    private Asset linkedAsset(PropertyDetail property) {
        if (property.getAssetId() == null) {
            return null;
        }
        try {
            return assetService.get(property.getAssetId());
        } catch (RecordNotFoundException ex) {
            return null;
        }
    }

    private void mirrorAsset(PropertyDetail property, Asset asset) {
        property.setAssetId(asset.getId());
        if (asset.getCampus() != null) {
            property.setCampusId(asset.getCampus().getId());
        }
        if (asset.getLocation() != null) {
            property.setLocationId(asset.getLocation().getId());
        }
        if (asset.getCostCenter() != null) {
            property.setCostCenterId(asset.getCostCenter().getId());
        }
        if (asset.getDepartmentId() != null) {
            property.setDepartmentId(asset.getDepartmentId());
        }
        if (StringUtils.hasText(asset.getFundSource())) {
            property.setFundSource(asset.getFundSource());
        }
    }

    private PropertyDetail enrich(PropertyDetail property) {
        if (property == null || property.getAssetId() == null) {
            return property;
        }
        try {
            Asset asset = assetService.get(property.getAssetId());
            property.setAssetNumber(asset.getAssetNumber());
            property.setAssetStatus(asset.getStatus());
        } catch (RecordNotFoundException ignored) {
            property.setAssetNumber(null);
            property.setAssetStatus(null);
        }
        return property;
    }

    private void enrichComponent(PropertyComponent component) {
        if (component.getAssetId() == null) {
            return;
        }
        try {
            Asset asset = assetService.get(component.getAssetId());
            component.setAssetNumber(asset.getAssetNumber());
            component.setAssetStatus(asset.getStatus());
        } catch (RecordNotFoundException ignored) {
            component.setAssetNumber(null);
            component.setAssetStatus(null);
        }
    }

    private String propertyAssetName(PropertyDetail property) {
        StringBuilder name = new StringBuilder("Property ").append(property.getAccountNumber());
        if (StringUtils.hasText(property.getHouseNumber()) || StringUtils.hasText(property.getStandNumber())) {
            name.append(" - ");
            if (StringUtils.hasText(property.getHouseNumber())) {
                name.append(property.getHouseNumber().trim());
            }
            if (StringUtils.hasText(property.getStandNumber())) {
                if (StringUtils.hasText(property.getHouseNumber())) {
                    name.append(" / ");
                }
                name.append(property.getStandNumber().trim());
            }
        }
        return name.toString();
    }

    private String normalizePropertyType(String propertyType) {
        if (!StringUtils.hasText(propertyType)) {
            return PropertyDetail.TYPE_BUILDING;
        }
        String normalized = propertyType.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "LAND" -> PropertyDetail.TYPE_LAND;
            case "INFRASTRUCTURE", "INFR", "INFRA" -> PropertyDetail.TYPE_INFRASTRUCTURE;
            case "OTHER" -> PropertyDetail.TYPE_OTHER;
            default -> PropertyDetail.TYPE_BUILDING;
        };
    }

    private boolean isDisposed(Asset asset) {
        return asset != null && "DISPOSED".equalsIgnoreCase(asset.getStatus());
    }

    private String trimUpper(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : null;
    }

    private PropertyDetail requireProperty(Long id) {
        PropertyDetail property = propertyDetailRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Property not found with id: " + id));
        if (property.isDeleted()) {
            throw new RecordNotFoundException("Property not found with id: " + id);
        }
        return property;
    }

    private PropertyServiceType requireServiceType(Long id) {
        PropertyServiceType serviceType = propertyServiceTypeRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Property service type not found with id: " + id));
        if (serviceType.isDeleted()) {
            throw new RecordNotFoundException("Property service type not found with id: " + id);
        }
        return serviceType;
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
