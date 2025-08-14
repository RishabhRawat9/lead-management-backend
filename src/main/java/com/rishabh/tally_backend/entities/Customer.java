package com.rishabh.tally_backend.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String mobile;
    private String city;
    private String email;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime registeredAt;

    private String state;
    private String pin;
    @ManyToOne
    @JoinColumn(name = "assigned_tcp_id")
    private TcpPartner assignedTcpPartner;

    private Long loanAmountRequired;
    private Long PotentialEarning;

    @ManyToOne
    @JoinColumn(name = "referred_by_customer_id")
    private Customer referredByCustomer;

    @OneToOne // for one profile only one role is there.
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Builder.Default
    @ToString.Exclude
    @OneToMany(mappedBy = "referredByCustomer")
    private List<Customer> referredCustomers = new ArrayList<>();

    private String referredBy;

    // the partner can set all this up;
    private String loanType;
    private String connected;
    private String caseStatus;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date disbursedDate;
    private Long disbursedAmount;
    private String currentStatus;

}
