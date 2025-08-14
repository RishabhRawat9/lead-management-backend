package com.rishabh.tally_backend.service;

import com.rishabh.tally_backend.entities.Customer;
import com.rishabh.tally_backend.entities.TcpPartner;
import com.rishabh.tally_backend.repository.CustomerRepository;
import com.rishabh.tally_backend.repository.TcpRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final TcpRepository tcpRepository;
    private final CustomerRepository customerRepository;



    public AdminService( TcpRepository tcpRepository,CustomerRepository customerRepository){

        this.tcpRepository = tcpRepository;
        this.customerRepository = customerRepository;
    }

    public List<TcpPartner> getPartners() {
        List<TcpPartner> tcpPartners = tcpRepository.findAll();

        return tcpPartners;
    }

    public List<Customer> getCustomers(){
        List<Customer> customers = customerRepository.findAll();
        return customers;
    }

        //the admin can see all the leads (not just associated to one partner);
}
