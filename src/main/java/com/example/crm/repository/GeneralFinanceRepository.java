package com.example.crm.repository;

import com.example.crm.model.GeneralFinance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface GeneralFinanceRepository extends JpaRepository<GeneralFinance, Long> {
}

