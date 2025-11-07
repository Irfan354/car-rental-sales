package com.arasmo.carrentalsales.carrentalsale_service.entity;


import com.arasmo.carrentalsales.carrentalsale_service.enums.RoleType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long id;

    @Column(name = "role", nullable = false)
    private String name;


    @Enumerated(EnumType.STRING)        //hybrid method - using Enum and bi-directional - onetomany,..
    @Column(name = "role_type", nullable = false)
    private RoleType roleType;
}