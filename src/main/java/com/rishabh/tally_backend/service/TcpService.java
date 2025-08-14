package com.rishabh.tally_backend.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rishabh.tally_backend.dto.SignupRequest;
import com.rishabh.tally_backend.entities.User;
import com.rishabh.tally_backend.entities.Customer;
import com.rishabh.tally_backend.entities.TcpPartner;
import com.rishabh.tally_backend.repository.TcpRepository;
import com.rishabh.tally_backend.repository.UserRepository;

@Service
@Transactional
public class TcpService {
    private final TcpRepository tcpPartnerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TcpService(TcpRepository tcpPartnerRepository,
            UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.tcpPartnerRepository = tcpPartnerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public List<Customer> getCustomerDetails(Long tcpPartnerId) {
        TcpPartner tcpPartner = tcpPartnerRepository.findById(tcpPartnerId)
                .orElseThrow(() -> new RuntimeException("Tcp partner not found"));
        return tcpPartner.getCustomers();
    }
}
