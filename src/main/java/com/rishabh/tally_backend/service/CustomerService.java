package com.rishabh.tally_backend.service;

import com.rishabh.tally_backend.dto.CustomerInfo;
import com.rishabh.tally_backend.dto.SignupRequest;
import com.rishabh.tally_backend.dto.UpdateCustomerDto;
import com.rishabh.tally_backend.entities.Customer;
import com.rishabh.tally_backend.entities.User;
import com.rishabh.tally_backend.repository.CustomerRepository;
import com.rishabh.tally_backend.repository.TcpRepository;
import com.rishabh.tally_backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final AssignTcpPartner assignTcpPartner;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public CustomerService(CustomerRepository customerRepository , AssignTcpPartner assignTcpPartner, UserRepository userRepository, PasswordEncoder passwordEncoder) {

        this.customerRepository = customerRepository;
        this.assignTcpPartner = assignTcpPartner;
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void addCustomer(SignupRequest request) {
        Optional<Customer> og_customer = customerRepository.findById(request.getId());

        User cust_user = User.builder().name(request.getName()).role("customer").password(passwordEncoder.encode(request.getPassword())).email(request.getEmail()).build();
        userRepository.save(cust_user);

        Customer new_customer = Customer.builder()
                .name(request.getName())
                .mobile(request.getMobile())
                .city(request.getCity())
                .registeredAt(LocalDateTime.now())
                .state(request.getState())
                .referredByCustomer(og_customer.get())
                .pin(request.getPin())
                .loanAmountRequired(request.getLoanAmountRequired())
                .user(cust_user)
                .email(request.getEmail()).build();

        customerRepository.save(new_customer);
        assignTcpPartner.assignTcpPartner(new_customer);
        System.out.println("added new user ");
    }

    public List<CustomerInfo> getCustomers(Long id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isPresent()) {
            List<Customer> list = customer.get().getReferredCustomers();
            List<CustomerInfo> cust_list = new java.util.ArrayList<>(list.stream().map(cust -> CustomerInfo.builder()
                    .state(cust.getState())
                    .name(cust.getName())
                    .pin(cust.getPin())
                    .city(cust.getCity())
                    .registeredAt(cust.getRegisteredAt())
                    .mobile(cust.getMobile())
                    .assignedTcpPartner(cust.getAssignedTcpPartner().getId())
                    .assignedTcpPartnerName(cust.getAssignedTcpPartner().getName())
                    .loanAmountRequired(cust.getLoanAmountRequired())
                    .build()).toList());
            Customer curr_cust = customer.get();
            CustomerInfo curr = CustomerInfo.builder().state(curr_cust.getState())
                    .name(curr_cust.getName())
                    .id(curr_cust.getId())
                    .pin(curr_cust.getPin())
                    .email(curr_cust.getEmail())
                    .registeredAt(curr_cust.getRegisteredAt())
                    .city(curr_cust.getCity())
                    .mobile(curr_cust.getMobile())
                    .assignedTcpPartner(curr_cust.getAssignedTcpPartner().getId())
                    .assignedTcpPartnerName(curr_cust.getAssignedTcpPartner().getName())
                    .loanAmountRequired(curr_cust.getLoanAmountRequired())
                    .build();
            cust_list.add(curr);
            return cust_list;
        } else {
            throw new RuntimeException("wrong customer id ig ");
        }

    }


}
