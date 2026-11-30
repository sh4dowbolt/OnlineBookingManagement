package com.suraev.OnlineBokingManagement.service;

import com.suraev.OnlineBokingManagement.entities.Branch;
import com.suraev.OnlineBokingManagement.repository.BranchRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchServiceRepository;

    public BranchServiceImpl(BranchRepository branchServiceRepository) {
        this.branchServiceRepository = branchServiceRepository;
    }

    @Override
    public Branch saveBranch(Branch branch) {
        return branchServiceRepository.save(branch);
    }

    public List<Branch> getAllBranches() {
        return branchServiceRepository.findAll();
    }
}
