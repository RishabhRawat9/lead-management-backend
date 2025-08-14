package com.rishabh.tally_backend.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.rishabh.tally_backend.dto.*;
import com.rishabh.tally_backend.entities.TcpPartner;
import com.rishabh.tally_backend.repository.CustomerRepository;
import com.rishabh.tally_backend.repository.TcpRepository;
import com.rishabh.tally_backend.service.AdminService;
import com.rishabh.tally_backend.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.neo4j.Neo4jProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.rishabh.tally_backend.entities.Customer;
import com.rishabh.tally_backend.service.TcpService;


@RestController
@RequestMapping("/api/auth")
public class Controller {

    private final TcpService tcpService;
    private final TcpRepository tcpRepository;
    private final AdminService adminService;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;


    public Controller(TcpRepository tcpRepository, TcpService tcpService, CustomerRepository customerRepository, AdminService adminService, CustomerService customerService) {
        this.tcpService = tcpService;
        this.customerRepository = customerRepository;
        this.adminService = adminService;
        this.tcpRepository = tcpRepository;
        this.customerService = customerService;
    }

    @PreAuthorize("hasRole('customer')")
    @GetMapping("/customer/{custId}")
    public ResponseEntity<?> getCustomerDetails(@PathVariable Long custId) {// here we just have to return the dashboard details.
        List<CustomerInfo> list = customerService.getCustomers(custId);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('customer')")
    @PostMapping("/customer/add")
    public ResponseEntity<?> addCustomer(@Valid @RequestBody SignupRequest request) {// here we just have to return the dashboard details.
        customerService.addCustomer(request);
        return new ResponseEntity<>("user added", HttpStatus.OK);
    }


    @PreAuthorize("hasRole('admin')")
    @GetMapping("/admin")
    public ResponseEntity<?> getDetails() {
        System.out.println("inside the admin controller");
        List<TcpPartner> tcpPartners = adminService.getPartners();

        List<TcpPartnerInfo> listPartner= tcpPartners.stream()
                .map(partner -> TcpPartnerInfo.builder()
                        .totalLeads(partner.getTotalLeads())
                        .connectedLeads(partner.getConnectedLeads())
                        .followUpLeads(partner.getFollowUpLeads())
                        .name(partner.getName())
                        .registeredAt(partner.getRegisteredAt())
                        .disbursedCases(partner.getDisbursedCases())
                        .rejectedCases(partner.getRejectedCases())
                        .sentToLenderCases(partner.getSentToLenderCases())
                        .disbursedAmount(partner.getDisbursedAmount())
                        .documentPendingCases(partner.getDocumentPendingCases()).build()
                )
                .toList();
        List<Customer> customers = adminService.getCustomers();
        List<CustomerInfo> listcustomer = customers.stream()
                .map(customer -> CustomerInfo
                        .builder()
                        .id(customer.getId())
                        .name(customer.getName())
                        .email(customer.getUser().getEmail())
                        .name(customer.getName())
                        .city(customer.getCity())
                        .state(customer.getState())
                        .pin(customer.getPin())
                        .registeredAt(customer.getRegisteredAt())
                        .mobile(customer.getMobile())
                        .loanAmountRequired(customer.getLoanAmountRequired())
                        .potentialEarning(customer.getPotentialEarning())
                        .assignedTcpPartner(customer.getAssignedTcpPartner().getId())
                        .caseStatus(customer.getCaseStatus())
                        .connected(customer.getConnected())
                        .disbursedAmount(customer.getDisbursedAmount())
                        .disbursedDate(customer.getDisbursedDate())
                        .loanType(customer.getLoanType())
                        .currentStatus(customer.getCurrentStatus())
                        .build())
                .toList();


        AuthResponse response = AuthResponse.builder()
                .customers(listcustomer)
                .partners(listPartner)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('partner')")
    @GetMapping("/partner/{tcpPartnerId}")
//need to check if requested partnerId and the loggedIn user id is the same o/w user can look at other partner data.
    //auth obj for logged in user.
    public List<CustomerInfo> getCustomerDetails(@PathVariable Long tcpPartnerId, Authentication auth) {
        String email = auth.getName(); // comes from JWT or login

        TcpPartner partner = tcpRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Partner not found"));

        if (!partner.getId().equals(tcpPartnerId)) {
            throw new AccessDeniedException("You are not allowed to access this partner's data");
        }
        List<Customer> customer_list = tcpService.getCustomerDetails(tcpPartnerId);
        List<CustomerInfo> list = customer_list.stream()
                .map(customer -> CustomerInfo
                        .builder()
                        .id(customer.getId())
                        .name(customer.getName())
                        .email(customer.getUser().getEmail())
                        .name(customer.getName())
                        .city(customer.getCity())
                        .registeredAt(customer.getRegisteredAt())
                        .state(customer.getState())
                        .pin(customer.getPin())
                        .mobile(customer.getMobile())
                        .loanAmountRequired(customer.getLoanAmountRequired())
                        .potentialEarning(customer.getPotentialEarning())
                        .assignedTcpPartner(customer.getAssignedTcpPartner().getId())
                        .caseStatus(customer.getCaseStatus())
                        .connected(customer.getConnected())
                        .disbursedAmount(customer.getDisbursedAmount())
                        .disbursedDate(customer.getDisbursedDate())
                        .loanType(customer.getLoanType())
                        .currentStatus(customer.getCurrentStatus())
                        .build())
                .toList();
        return list;
    }

    @PreAuthorize("hasRole('partner')")
    @PatchMapping("/partner/update/{id}")
    public ResponseEntity<?> updateCustomerDetails(@PathVariable Long id, @Valid @RequestBody UpdateCustomerDto dto) {
        //save whatever data came to the customer.
        System.out.println("updating customer.");
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        //get the assigned tcp partner id.
        Optional<TcpPartner> tcpPartner = tcpRepository.findById(customer.getAssignedTcpPartner().getId());
        boolean partner_assigned = false;


        if (dto.getConnected() != null) {
            customer.setConnected(dto.getConnected());
            tcpPartner.ifPresent(partner ->
                    partner.setConnectedLeads(partner.getConnectedLeads() + 1)
            );

        }
        if(dto.getLoanType()!=null){
            customer.setLoanType(dto.getLoanType());
        }
        if (dto.getCaseStatus() != null) {
            String status = dto.getCaseStatus().toLowerCase();
            customer.setCaseStatus(dto.getCaseStatus());

            switch (status) {
                case "follow up":
                    tcpPartner.ifPresent(partner ->
                            partner.setFollowUpLeads(partner.getFollowUpLeads() + 1));
                    break;

                case "pending to connect":
                    tcpPartner.ifPresent(partner ->
                            partner.setConnectedLeads(partner.getConnectedLeads() + 1));
                    break;

                case "send to lender":
                    tcpPartner.ifPresent(partner ->
                            partner.setSentToLenderCases(partner.getSentToLenderCases() + 1));
                    break;

                case "approved":
                    tcpPartner.ifPresent(partner ->
                            partner.setDisbursedCases(partner.getDisbursedCases() + 1));
                    break;

                case "rejected":
                    tcpPartner.ifPresent(partner ->
                            partner.setRejectedCases(partner.getRejectedCases() + 1));
                    break;


            }
        }

        if (dto.getDisbursedDate() != null) {
            customer.setDisbursedDate(dto.getDisbursedDate());
        }
        if (dto.getDisbursedAmount() != null) {
            customer.setDisbursedAmount(dto.getDisbursedAmount());
            tcpPartner.ifPresent(partner -> partner.setDisbursedAmount(partner.getDisbursedAmount() + dto.getDisbursedAmount()));
            tcpPartner.ifPresent(partner -> partner.setDisbursedCases(partner.getDisbursedCases() + 1));
        }
        if (dto.getCurrentStatus() != null) customer.setCurrentStatus(dto.getCurrentStatus());
        customerRepository.save(customer);
        //here only we would need to also update related fields of the partner aswell,like connected and other

        return ResponseEntity.ok("user updated");
    }
}
