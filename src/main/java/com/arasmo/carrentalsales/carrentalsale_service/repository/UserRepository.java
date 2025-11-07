package com.arasmo.carrentalsales.carrentalsale_service.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.arasmo.carrentalsales.carrentalsale_service.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long>{

    // jwt 
    Optional<User> findByUsername(String username);     //Optional: A container that may or may not contain a non-null value
    boolean existsByEmail(String email);

    //OTP, reset paswd
        Optional<User> findByEmail(String email);
    Optional<User> findByMobile(String mobile);
    Optional<User> findById(User userId);
} 
