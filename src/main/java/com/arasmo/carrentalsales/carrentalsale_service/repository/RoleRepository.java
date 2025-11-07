package com.arasmo.carrentalsales.carrentalsale_service.repository;

import com.arasmo.carrentalsales.carrentalsale_service.entity.Role;
import com.arasmo.carrentalsales.carrentalsale_service.enums.RoleType;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role,Long>{

     Optional<Role> findByRoleType(RoleType requestedRole);       //JpaRepository<EntityType, IDType>
       boolean existsByRoleType(RoleType roleType);       // Changed from existsByCode
    Optional<Role> findByName(String name);                                                                   // so entity - Role, Id - long Datatype

}

