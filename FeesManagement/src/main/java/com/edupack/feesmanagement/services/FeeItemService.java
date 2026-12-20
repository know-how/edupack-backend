package com.edupack.feesmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.services.commands.CreateFeeItem;

public interface FeeItemService extends DomainService<FeeItem, CreateFeeItem, CreateFeeItem> {
}
