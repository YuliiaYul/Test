package com.example.crm.repository;

import com.example.crm.model.AudienceSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AudienceScheduleRepository extends JpaRepository<AudienceSchedule, Long> {
    // Шукаємо всі заняття на певну дату
    List<AudienceSchedule> findAllByLessonDate(LocalDate lessonDate);
}