package com.suraev.OnlineBokingManagement.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "branches")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String phoneNumber;
    private String description;
    @Column(name = "is_active")
    private Boolean isActive;

    /*@OneToMany
    private List<Review> reviews;
    @OneToMany
    private List<Photo> portfolio;*/

}
