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

    @OneToOne
    private DefaultService defaultService;

    @OneToOne
    private Master master;




}
