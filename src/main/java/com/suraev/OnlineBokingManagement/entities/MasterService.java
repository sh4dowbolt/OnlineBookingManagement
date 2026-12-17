package com.suraev.OnlineBokingManagement.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Duration;

@Table(name = "master_services")
@Entity
public class MasterService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    //private Photo photo;
    private Integer duration;
    private BigDecimal price;
    private Boolean isActive;

    @ManyToOne
    @JoinColumn(name = "default_service_id")
    private DefaultService defaultService;

    @ManyToOne
    @JoinColumn(name = "master_id")
    private Master master;

}
