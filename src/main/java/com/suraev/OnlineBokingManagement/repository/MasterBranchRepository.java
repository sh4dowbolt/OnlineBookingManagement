package com.suraev.OnlineBokingManagement.repository;

import com.suraev.OnlineBokingManagement.entities.MasterBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MasterBranchRepository extends JpaRepository<MasterBranch, Long> {

    Optional<MasterBranch> findByMasterIdAndIsActiveTrue(Long masterId);
    Optional<MasterBranch> findByMasterIdAndBranchIdAndIsActiveTrue(Long masterId, Long branchId);
    boolean existsByMasterIdAndBranchIdAndIsActiveTrue(Long masterId, Long branchId);
    Optional<MasterBranch> findByMasterIdAndIsPrimaryTrue(Long masterId);
    Optional<MasterBranch> findByBranchIdAndIsActiveTrue(Long branchId);

}
