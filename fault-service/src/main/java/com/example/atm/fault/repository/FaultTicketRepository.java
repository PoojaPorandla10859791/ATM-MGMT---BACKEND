package com.example.atm.fault.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.fault.entity.FaultTicket;

public interface FaultTicketRepository
        extends JpaRepository<FaultTicket, Long> {

}