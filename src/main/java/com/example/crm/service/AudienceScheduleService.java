package com.example.crm.service;

import com.example.crm.model.AudienceSchedule;
import com.example.crm.repository.AudienceScheduleRepository;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
import java.util.List;

@Service
public class AudienceScheduleService {
    private final AudienceScheduleRepository repository;

    public AudienceScheduleService(AudienceScheduleRepository repository) {
        this.repository = repository;
    }

    public List<AudienceSchedule> getAll() { return repository.findAll(); }
    public void delete(Long id) { repository.deleteById(id); }

    public void save(AudienceSchedule newLesson) throws Exception {
        // 1. Отримуємо всі заняття на цю дату
        List<AudienceSchedule> existingLessons = repository.findAllByLessonDate(newLesson.getLessonDate());

        // 2. Розбираємо час нового заняття
        String[] newTimes = newLesson.getLessonTime().split("-");
        LocalTime newStart = LocalTime.parse(newTimes[0]);
        LocalTime newEnd = LocalTime.parse(newTimes[1]);

        for (AudienceSchedule existing : existingLessons) {
            // Пропускаємо перевірку з самим собою при редагуванні
            if (newLesson.getId() != null && newLesson.getId().equals(existing.getId())) continue;

            // 3. Розбираємо час існуючого заняття
            String[] extTimes = existing.getLessonTime().split("-");
            LocalTime extStart = LocalTime.parse(extTimes[0]);
            LocalTime extEnd = LocalTime.parse(extTimes[1]);

            // Логіка перевірки перетину часу: (StartA < EndB) AND (EndA > StartB)
            boolean isOverlapping = newStart.isBefore(extEnd) && newEnd.isAfter(extStart);

            if (isOverlapping) {
                // Перевірка конфлікту аудиторії
                if (existing.getRoomNumber().equals(newLesson.getRoomNumber())) {
                    throw new Exception("Конфлікт! Аудиторія " + newLesson.getRoomNumber() + " вже зайнята в цей час.");
                }

                // Перевірка конфлікту викладача
                if (existing.getTeacherName().equals(newLesson.getTeacherName())) {
                    throw new Exception("Конфлікт! Викладач " + newLesson.getTeacherName() + " вже має урок у цей час.");
                }

                // Перевірка конфлікту учня
                if (existing.getGroupName().equals(newLesson.getGroupName())) {
                    throw new Exception("Конфлікт! Учень " + newLesson.getGroupName() + " вже записаний на інше заняття в цей час.");
                }
            }
        }

        // Якщо жоден конфлікт не спрацював — зберігаємо
        repository.save(newLesson);
    }
}