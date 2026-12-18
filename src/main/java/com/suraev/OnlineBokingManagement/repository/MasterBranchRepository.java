package com.suraev.OnlineBokingManagement.repository;

import com.suraev.OnlineBokingManagement.entities.MasterBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MasterBranchRepository extends JpaRepository<MasterBranch, Long> {


    List<MasterBranch> findAllByMasterAndIsActiveTrue(Long masterId);
    List<MasterBranch> findAllByMaster(Long masterId);

    boolean existsByMasterAndIsActiveTrueAndIdNotIn(Long masterId, Long id);

    boolean existsByMaster(Long masterId);

    Optional<MasterBranch> findByMasterIdAndIsActiveTrue(Long masterId);
    Optional<MasterBranch> findByMasterIdAndBranchIdAndIsActiveTrue(Long masterId, Long branchId);

    boolean existsByMasterIdAndBranchIdAndIsActiveTrue(Long masterId, Long branchId);

    Optional<MasterBranch> findByMasterIdAndIsPrimaryTrue(Long masterId);

    Optional<MasterBranch> findByBranchIdAndIsActiveTrue(Long branchId);


    @Query("""
            UPDATE MasterBranch mb
                        SET mb.isPrimary=false
                        WHERE mb.master=:masterId
                              and mb.isPrimary=true
            """)
    void clearPrimaryForMaster(@Param("masterId") Long masterId);

}
