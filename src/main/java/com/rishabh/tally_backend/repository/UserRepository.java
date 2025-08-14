package com.rishabh.tally_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rishabh.tally_backend.entities.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

}