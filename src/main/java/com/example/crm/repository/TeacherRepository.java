package com.example.crm.repository;

import com.example.crm.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.crm.model.Teacher;
public interface TeacherRepository extends JpaRepository<Teacher, Long> {}