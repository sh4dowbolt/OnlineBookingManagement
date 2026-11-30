package com.suraev.OnlineBokingManagement.repository;

import com.suraev.OnlineBokingManagement.entities.MasterService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MasterServiceRepository extends JpaRepository<MasterService, Long> {
    Optional <MasterService> findByMasterId(Long masterId);
}
