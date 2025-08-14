package com.rishabh.tally_backend.service;

import java.util.List;
import java.util.Optional;

import com.rishabh.tally_backend.repository.TcpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rishabh.tally_backend.entities.Customer;
import com.rishabh.tally_backend.entities.TcpPartner;
import com.rishabh.tally_backend.entities.User;
import com.rishabh.tally_backend.repository.CustomerRepository;
import com.rishabh.tally_backend.repository.UserRepository;

import javax.swing.text.html.Option;

@Service
public class AssignTcpPartner {

    private final CustomerRepository customerRepository;
    private final TcpRepository tcpRepository;
    public AssignTcpPartner(TcpRepository tcpRepository, CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
        this.tcpRepository =tcpRepository;
    }
    //this is not concurrency safe. the set referred count updates can be lost if multiple people do it
    //at the same time

    public Optional<TcpPartner> getTcpPartner(Long index) {
        List<TcpPartner> tcpPartners = tcpRepository.findAll();
        if(tcpPartners.isEmpty()){
            return Optional.empty();
        }
        TcpPartner tcpPartner = tcpPartners.get((int)((index==null?0:index) % (tcpPartners.size())));

        return Optional.of(tcpPartner);
    }
    public void assignTcpPartnerWithCode(Customer customer, Long partnerId){
        Optional<TcpPartner> partner = tcpRepository.findById(partnerId);
        if (partner.isPresent()) {
            TcpPartner tcp = partner.get();

            customer.setAssignedTcpPartner(tcp);
            customer.setReferredBy(tcp.getName());

            Long currentCount = tcp.getReferredCount() != null ? tcp.getReferredCount() : 0L;
            tcp.setReferredCount(currentCount + 1);

            customerRepository.save(customer);
            tcpRepository.save(tcp);
        }
    }

    public void assignTcpPartner(Customer customer) {
        Optional<TcpPartner> tcpPartner = getTcpPartner(customer.getId());
        System.out.println(customer.getId());
        if(tcpPartner.isEmpty()){
            customerRepository.save(customer);
            return;
        }
        TcpPartner partner = tcpPartner.get();
        partner.setTotalLeads(partner.getTotalLeads()+1);
        //also set other details.
        customer.setAssignedTcpPartner(partner);

        customerRepository.save(customer);
    }
}
