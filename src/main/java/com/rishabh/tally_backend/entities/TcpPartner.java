package com.rishabh.tally_backend.entities;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.*;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TcpPartner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne // so for one tcp partner we can have multiple users assigned to them and we //
              // need to assign these on a round robiin basis.
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


    @ToString.Exclude
    @OneToMany(mappedBy = "assignedTcpPartner")
    private List<Customer> customers;

    private String name;
    private String email;
    private String password;

    private Long referredCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime registeredAt;

    private String referralCode;
    // stats
    private int totalLeads;
    private int connectedLeads;
    private int followUpLeads;
    private int disbursedCases;
    private long disbursedAmount;
    private int rejectedCases;
    private int documentPendingCases;
    private int sentToLenderCases;
}