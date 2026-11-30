package com.suraev.OnlineBokingManagement.service;

import com.suraev.OnlineBokingManagement.entities.DefaultService;
import com.suraev.OnlineBokingManagement.repository.DefaultServiceRepository;

import java.util.List;

public class DefaultServService {

    private DefaultServiceRepository repository;

    List<DefaultService> findByBranchId(Long branchId) {
        return repository.findByBranchIdAndIsActiveTrue(branchId);
    }

}



