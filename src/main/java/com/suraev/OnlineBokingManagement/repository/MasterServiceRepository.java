package com.suraev.OnlineBokingManagement.repository;

import com.suraev.OnlineBokingManagement.entities.MasterService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MasterServiceRepository extends JpaRepository<MasterService, Long> {
     List<MasterService> findAllByMasterId(Long masterId);
     boolean existsByMasterIdAndDefaultServiceId(Long masterId, Long defaultServiceId);

     @Query("""
                SELECT ms FROM MasterService ms
                JOIN FETCH ms.defaultService ds
                JOIN FETCH ms.master m
                 WHERE ds.isActive = true
                 AND m.isActive = true
                 AND (:branchId IS NULL OR ds.branch.id = :branchId)
                             AND EXISTS (
                                         SELECT 1 FROM MasterBranch mb
                                                     WHERE mb.branch.id = ds.branch.id
                                                     AND mb.master.id = :masterId
                                                     AND mb.isActive=true
                                         )
            """)
     List<MasterService> findVisibleByMasterId(@Param("masterId") Long masterId,
                                               @Param("branchId") Long branchId);


}
