package com.example.crm.service;

import com.example.crm.model.Student;
import com.example.crm.repository.StudentRepository; // Імпортуйте ваш репозиторій
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StudentService {

    // Оголошуємо поле repository
    private final StudentRepository repository;

    // Впроваджуємо залежність через конструктор
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    // Метод, який ми викликаємо в панелі
    public Student getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Student save(Student student) {
        return repository.save(student); // Додаємо return і змінюємо void на Student
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}