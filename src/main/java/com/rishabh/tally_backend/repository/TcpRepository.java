package com.rishabh.tally_backend.repository;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rishabh.tally_backend.entities.TcpPartner;

import java.util.List;
import java.util.Optional;

@Repository
public interface TcpRepository extends JpaRepository<TcpPartner, Long> {

    Optional<TcpPartner> findById(Long Id);
    Optional<TcpPartner> findByEmail(String Email);
}