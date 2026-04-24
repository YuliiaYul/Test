package com.example.crm.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "audience_schedule")
@Data
public class AudienceSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate lessonDate;

    private String roomNumber;    // Номер аудиторії
    private String dayOfWeek;     // Понеділок, Вівторок...
    private String lessonTime;    // Напр: "14:00 - 15:30"
    private String discipline;    // Назва предмету
    private String teacherName;   // Прізвище викладача
    private String groupName;     // Учень або група
}