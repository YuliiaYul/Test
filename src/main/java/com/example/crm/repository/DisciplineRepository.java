package com.example.crm.repository;

import com.example.crm.model.Discipline; // ПЕРЕВІРТЕ ІМПОРТ
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DisciplineRepository extends JpaRepository<Discipline, Long> {
}