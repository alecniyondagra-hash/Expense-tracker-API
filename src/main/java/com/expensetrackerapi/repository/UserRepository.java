// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.repository;

import com.expensetrackerapi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findAll();
}
