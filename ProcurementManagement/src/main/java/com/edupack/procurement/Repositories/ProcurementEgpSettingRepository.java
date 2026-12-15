package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementEgpSetting;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProcurementEgpSettingRepository extends BaseDao<ProcurementEgpSetting> {

    Optional<ProcurementEgpSetting> findFirstByDeletedFalseOrderByIdAsc();
}
