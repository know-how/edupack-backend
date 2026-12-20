package com.edupack.feesmanagement.services;

import com.edupack.feesmanagement.Models.FeeWaiver;
import com.edupack.feesmanagement.services.commands.FeeFeatureCommands;

import java.util.List;

public interface FeeWaiverService {
    List<FeeWaiver> findAll();
    List<FeeWaiver> findByStudent(Long studentId);
    FeeWaiver create(FeeFeatureCommands.CreateFeeWaiver command);
    FeeWaiver setStatus(Long id, String status, String username);
    void delete(Long id);
}
