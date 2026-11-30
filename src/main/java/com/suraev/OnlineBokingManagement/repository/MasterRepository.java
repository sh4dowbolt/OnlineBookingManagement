package com.suraev.OnlineBokingManagement.repository;

import com.suraev.OnlineBokingManagement.entities.Master;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MasterRepository extends JpaRepository<Master, Long> {

    Optional<Master> findByIdAndIsActiveTrue(Long id);
}
