package com.edupack.vouchermanagement.services;

import com.edupack.vouchermanagement.Model.VoucherVirement;
import com.edupack.vouchermanagement.services.commands.CreateVirementCommand;

import java.util.List;

public interface VirementService {

    VoucherVirement create(CreateVirementCommand command);

    List<VoucherVirement> list(String status);

    VoucherVirement approve(Long id, String authorisedBy);

    VoucherVirement reject(Long id, String authorisedBy);
}
