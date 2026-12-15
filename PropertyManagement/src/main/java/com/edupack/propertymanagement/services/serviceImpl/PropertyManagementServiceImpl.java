package com.edupack.propertymanagement.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.propertymanagement.Model.PropertyConnection;
import com.edupack.propertymanagement.Model.PropertyDependant;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.propertymanagement.Model.PropertyDisconnection;
import com.edupack.propertymanagement.Model.PropertyDocument;
import com.edupack.propertymanagement.Model.PropertyOwnership;
import com.edupack.propertymanagement.Model.PropertyServiceType;
import com.edupack.propertymanagement.Repositories.PropertyConnectionRepository;
import com.edupack.propertymanagement.Repositories.PropertyDependantRepository;
import com.edupack.propertymanagement.Repositories.PropertyDetailRepository;
import com.edupack.propertymanagement.Repositories.PropertyDisconnectionRepository;
import com.edupack.propertymanagement.Repositories.PropertyDocumentRepository;
import com.edupack.propertymanagement.Repositories.PropertyOwnershipRepository;
import com.edupack.propertymanagement.Repositories.PropertyServiceTypeRepository;
import com.edupack.propertymanagement.services.PropertyManagementService;
import com.edupack.propertymanagement.services.commands.CreatePropertyCommand;
import com.edupack.propertymanagement.services.commands.DependantCommand;
import com.edupack.propertymanagement.services.commands.DisconnectionCommand;
import com.edupack.propertymanagement.services.commands.DocumentCommand;
import com.edupack.propertymanagement.services.commands.OwnershipChangeCommand;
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

import java.util.ArrayList;
import java.util.List;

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
        return propertyDetailRepository.findAll(specification, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyDetail findById(Long id) {
        return requireProperty(id);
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
        return propertyDetailRepository.save(property);
    }

    @Override
    public PropertyDetail update(Long id, UpdatePropertyCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Property update payload is required");
        }
        PropertyDetail property = requireProperty(id);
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
        return propertyDetailRepository.save(property);
    }

    @Override
    public void softDelete(Long id) {
        PropertyDetail property = requireProperty(id);
        property.setDeleted(true);
        property.setActive(false);
        propertyDetailRepository.save(property);
    }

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
        return propertyOwnershipRepository.save(ownership);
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
