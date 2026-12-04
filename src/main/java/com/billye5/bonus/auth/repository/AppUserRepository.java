package com.billye5.bonus.auth.repository;

import com.billye5.bonus.auth.entity.AppUser;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @Query("SELECT u FROM AppUser u LEFT JOIN FETCH u.employee WHERE u.username = :username")
    Optional<AppUser> findByUsername(String username);
}
