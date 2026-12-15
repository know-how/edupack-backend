package com.edupack.assetmanagement.services;

import com.edupack.assetmanagement.Model.AssetCategory;
import com.edupack.assetmanagement.Model.AssetClassification;
import com.edupack.assetmanagement.Model.AssetGroup;
import com.edupack.assetmanagement.Model.AssetLocation;
import com.edupack.assetmanagement.Model.AssetType;
import com.edupack.assetmanagement.services.commands.AssetGroupCommand;
import com.edupack.assetmanagement.services.commands.AssetLocationCommand;
import com.edupack.assetmanagement.services.commands.AssetTypeCommand;
import com.edupack.assetmanagement.services.commands.CategoryCommand;
import com.edupack.assetmanagement.services.commands.ClassificationCommand;

import java.util.List;

public interface AssetConfigurationService {

    List<AssetClassification> listClassifications();

    AssetClassification createClassification(ClassificationCommand command);

    AssetClassification updateClassification(Long id, ClassificationCommand command);

    void deleteClassification(Long id);

    List<AssetCategory> listCategories();

    AssetCategory createCategory(CategoryCommand command);

    AssetCategory updateCategory(Long id, CategoryCommand command);

    void deleteCategory(Long id);

    List<AssetType> listTypes();

    AssetType createType(AssetTypeCommand command);

    AssetType updateType(Long id, AssetTypeCommand command);

    void deleteType(Long id);

    List<AssetGroup> listGroups();

    AssetGroup createGroup(AssetGroupCommand command);

    AssetGroup updateGroup(Long id, AssetGroupCommand command);

    void deleteGroup(Long id);

    List<AssetLocation> listLocations();

    AssetLocation createLocation(AssetLocationCommand command);

    AssetLocation updateLocation(Long id, AssetLocationCommand command);

    void deleteLocation(Long id);
}
