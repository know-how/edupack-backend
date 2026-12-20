package com.edupack.propertymanagement.services;

import com.edupack.propertymanagement.Model.PropertyComponent;
import com.edupack.propertymanagement.Model.PropertyConnection;
import com.edupack.propertymanagement.Model.PropertyDependant;
import com.edupack.propertymanagement.Model.PropertyDetail;
import com.edupack.propertymanagement.Model.PropertyDisconnection;
import com.edupack.propertymanagement.Model.PropertyDocument;
import com.edupack.propertymanagement.Model.PropertyOwnership;
import com.edupack.propertymanagement.Model.PropertyServiceType;
import com.edupack.propertymanagement.services.commands.CommissionPropertyCommand;
import com.edupack.propertymanagement.services.commands.CreatePropertyCommand;
import com.edupack.propertymanagement.services.commands.DependantCommand;
import com.edupack.propertymanagement.services.commands.PropertyComponentCommand;
import com.edupack.propertymanagement.services.commands.DisconnectionCommand;
import com.edupack.propertymanagement.services.commands.DocumentCommand;
import com.edupack.propertymanagement.services.commands.OwnershipChangeCommand;
import com.edupack.propertymanagement.services.commands.ReconnectionCommand;
import com.edupack.propertymanagement.services.commands.UpdatePropertyCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PropertyManagementService {

    record DashboardStats(long propertyCount, long activeDisconnectionCount, long documentCount) {
    }

    Page<PropertyDetail> findAll(Pageable pageable, String searchQuery);

    PropertyDetail findById(Long id);

    PropertyDetail create(CreatePropertyCommand command);

    PropertyDetail update(Long id, UpdatePropertyCommand command);

    void softDelete(Long id);

    List<PropertyComponent> listComponents(Long propertyId);

    PropertyComponent addComponent(Long propertyId, PropertyComponentCommand command);

    void removeComponent(Long componentId);

    PropertyDetail commission(Long propertyId, CommissionPropertyCommand command);

    List<PropertyDependant> listDependants(Long propertyId);

    PropertyDependant addDependant(Long propertyId, DependantCommand command);

    void removeDependant(Long dependantId);

    List<PropertyOwnership> listOwnership(Long propertyId);

    PropertyOwnership changeOwnership(Long propertyId, OwnershipChangeCommand command);

    List<PropertyDisconnection> listDisconnections(Long propertyId);

    PropertyDisconnection disconnect(Long propertyId, DisconnectionCommand command);

    PropertyConnection reconnect(Long disconnectionId, ReconnectionCommand command);

    List<PropertyDocument> listDocuments(Long propertyId);

    PropertyDocument addDocument(Long propertyId, DocumentCommand command);

    void removeDocument(Long documentId);

    List<PropertyServiceType> listServiceTypes();

    PropertyServiceType createServiceType(String name);

    PropertyServiceType updateServiceType(Long id, String name);

    void deleteServiceType(Long id);

    DashboardStats dashboard();
}
