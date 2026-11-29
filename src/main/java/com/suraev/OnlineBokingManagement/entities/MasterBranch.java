package com.suraev.OnlineBokingManagement.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.DialectOverride;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.beans.factory.annotation.Value;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "master_branches")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasterBranch {

    public MasterBranch(Branch branchId, Master masterId, Boolean isActive, Boolean isPrimary, LocalDate startDate, LocalDate endDate) {
        this.masterId = masterId;
        this.branchId = branchId;
        this.isActive = isActive;
        this.isPrimary = isPrimary;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "master_id", nullable = false)
    private Master masterId;

    @ManyToOne
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branchId;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "is_primary")
    private Boolean isPrimary;

    @Column(name = "valid_date_from")
    private LocalDate startDate;

    @Column(name = "valid_date_to" )
    private LocalDate endDate;

    @Column(name = "create_date")
    @CreationTimestamp
    private Timestamp createdAt;

    @Column(name = "update_date")
    @UpdateTimestamp
    private Timestamp updatedAt;


}

