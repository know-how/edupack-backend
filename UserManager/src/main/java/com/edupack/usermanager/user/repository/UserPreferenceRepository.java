package com.edupack.usermanager.user.repository;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.usermanager.user.model.UserPreference;

import java.util.List;
import java.util.Optional;

public interface UserPreferenceRepository extends BaseDao<UserPreference> {

    List<UserPreference> findByUser_Id(Long userId);

    Optional<UserPreference> findByUser_IdAndCategoryAndPrefKey(Long userId, String category, String prefKey);
}
