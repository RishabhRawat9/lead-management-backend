package com.rishabh.tally_backend.service;

import com.rishabh.tally_backend.dto.AuthResponse;
import com.rishabh.tally_backend.dto.CustomerInfo;
import com.rishabh.tally_backend.dto.LoginRequest;
import com.rishabh.tally_backend.dto.SignupRequest;
import com.rishabh.tally_backend.dto.TcpPartnerInfo;

import com.rishabh.tally_backend.entities.TcpPartner;
import com.rishabh.tally_backend.entities.Customer;
import com.rishabh.tally_backend.entities.User;
import com.rishabh.tally_backend.repository.CustomerRepository;
import com.rishabh.tally_backend.repository.TcpRepository;
import com.rishabh.tally_backend.repository.UserRepository;
import com.rishabh.tally_backend.security.JwtService;
import io.jsonwebtoken.Jwt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    // ok so first of all this is the signup request so we check if user is already
    // the db if he is we disallow the request
    // o/w we create a new user and save him to the db.
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final TcpRepository tcpRepository;
    private final AssignTcpPartner assignPartner;

    @Value("${ADMIN.CODE}")
    private long code;

    public AuthService(UserRepository userRepository, JwtService jwtService, PasswordEncoder passwordEncoder,
            CustomerRepository customerRepository, TcpRepository tcpRepository, AssignTcpPartner assignPartner) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.customerRepository = customerRepository;
        this.tcpRepository = tcpRepository;
        this.assignPartner = assignPartner;

    }

    public AuthResponse login(LoginRequest request) {
        // get the mail and the password fetch the user make the authresponse object
        // send the user back
        Optional<User> user = userRepository.findByEmail(request.getEmail());
        if (user.isPresent()) {
            boolean matches = passwordEncoder.matches(request.getPassword(), user.get().getPassword());
            if (matches) {
                String token = jwtService.generateToken(user.get());
                AuthResponse.AuthResponseBuilder authResponse = AuthResponse.builder().token(token);
                if (user.get().getRole().equalsIgnoreCase("partner")) {
                    Optional<TcpPartner> tcpPartner = tcpRepository.findByEmail(request.getEmail());
                    TcpPartnerInfo partnerInfo = TcpPartnerInfo.builder()
                            .id(tcpPartner.get().getId())
                            .name(tcpPartner.get().getName())
                            .email(tcpPartner.get().getEmail())
                            .build();
                    authResponse.partnerInfo(partnerInfo);
                    authResponse.role("partner");
                } else if (user.get().getRole().equalsIgnoreCase("customer")) {
                    Optional<Customer> customer = customerRepository.findByEmail(request.getEmail());
                    CustomerInfo customerInfo = CustomerInfo.builder()
                            .id(customer.get().getId())
                            .name(customer.get().getName())
                            .email(request.getEmail())
                            .build();
                    authResponse.customerInfo(customerInfo);
                    authResponse.role("customer");
                } else if (user.get().getRole().equalsIgnoreCase("admin")) {
                    authResponse.role("admin");
                }

                AuthResponse response = authResponse.build();
                return response;
            }

        }
        throw new RuntimeException("invalid credentials");

    }

    public AuthResponse signup(SignupRequest request) {

        Optional<User> userInfo = userRepository.findByEmail(request.getEmail());
        if (userInfo.isPresent()) {
            throw new DuplicateKeyException("User already exists with email: " + request.getEmail());
        }
        String password = passwordEncoder.encode(request.getPassword());
        if ("ADMIN".equalsIgnoreCase(request.getRole()) && request.getAdminCode() == code) {
            User user = User.builder()
                    .email(request.getEmail())
                    .name(request.getName())
                    .password(password)
                    .role(request.getRole())
                    .build();
            userRepository.save(user);
            String token = jwtService.generateToken(user);
            AuthResponse response = AuthResponse.builder().token(token).build();
            return response;
        } else if ("ADMIN".equalsIgnoreCase(request.getRole()) && request.getAdminCode() != code) {
            throw new AccessDeniedException("Wrong admin credentials");
        }
        User user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .password(password)
                .role(request.getRole())
                .build();
        userRepository.save(user);

        String role = request.getRole();
        String token = jwtService.generateToken(user);
        if ("PARTNER".equalsIgnoreCase(role)) {
            String name = request.getName().replaceAll("\\s+", "").toLowerCase();
            String code = name + "-" + 123;
            TcpPartner tcpPartner = TcpPartner.builder()
                    .user(user)
                    .name(request.getName())
                    .email(request.getEmail())
                    .registeredAt(LocalDateTime.now())
                    .referralCode(code)
                    .password(password)
                    .build();
            tcpPartner = tcpRepository.save(tcpPartner);
            TcpPartnerInfo partnerInfo = TcpPartnerInfo.builder()
                    .id(tcpPartner.getId())
                    .name(tcpPartner.getName())
                    .email(tcpPartner.getEmail())
                    .referralCode(code)
                    .registeredAt(tcpPartner.getRegisteredAt())
                    .state(request.getState())
                    .city(request.getCity())
                    .build();

            AuthResponse response = AuthResponse.builder()
                    .token(token)
                    .partnerInfo(partnerInfo)
                    .build();
            return response;
        } else if ("CUSTOMER".equalsIgnoreCase(role)) {
            // inside the request look for the referral code;

            Customer customer = Customer.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .mobile(request.getMobile())
                    .city(request.getCity())
                    .state(request.getState())
                    .registeredAt(LocalDateTime.now())
                    .pin(request.getPin())
                    .loanAmountRequired(request.getLoanAmountRequired())
                    .user(user)
                    .PotentialEarning(
                            "SOMEONE_ELSE".equalsIgnoreCase(request.getLoanFor()) ? request.getPotentialEarning()
                                    : null)
                    .build();
            System.out.println("customer built");
            customerRepository.save(customer);
            // now with the referral code system i need to first check if the request has a
            // referral code in it or not.
            if (request.getReferralCode() != null) {
                System.out.println(request.getReferralCode());
                assignPartner.assignTcpPartnerWithCode(customer, Long.parseLong(request.getReferralCode()));// the code
                                                                                                            // is just
                                                                                                            // the id
                                                                                                            // for now .
            } else {
                assignPartner.assignTcpPartner(customer);
            }
            // i am assuming that the partners already exist in the system because otherwise
            // we could have a situation where some of the customers could have no tcp
            // assigned..

            // assign partner automatically saves the customer
            CustomerInfo customerInfo = CustomerInfo.builder()
                    .id(customer.getId())
                    .name(customer.getName())
                    .mobile(customer.getMobile())
                    .state(customer.getState())
                    .city(customer.getCity())
                    .registeredAt(customer.getRegisteredAt())
                    .pin(customer.getPin())
                    .assignedTcpPartner(customer.getId())
                    .loanAmountRequired(customer.getLoanAmountRequired())
                    .potentialEarning(customer.getPotentialEarning())
                    .build();

            AuthResponse response = AuthResponse.builder()
                    .token(token)
                    .customerInfo(customerInfo)
                    .build();
            return response;
        }
        throw new RuntimeException("invalid role");

    }
}
