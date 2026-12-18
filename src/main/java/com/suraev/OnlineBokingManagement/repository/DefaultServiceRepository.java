package com.suraev.OnlineBokingManagement.repository;

import com.suraev.OnlineBokingManagement.entities.DefaultService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DefaultServiceRepository extends JpaRepository<DefaultService, Long> {
    List<DefaultService> findByBranchIdAndIsActiveTrue(Long branchId);

    Optional<DefaultService> findByIdAndIsActiveTrue(Long id);

}
