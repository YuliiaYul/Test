package com.example.crm.service;

import com.example.crm.model.Teacher;
import com.example.crm.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TeacherService {
    private final TeacherRepository repository;
    public TeacherService(TeacherRepository repository) { this.repository = repository; }

    public List<Teacher> getAll() { return repository.findAll(); }
    public Teacher save(Teacher teacher) { return repository.save(teacher); }
    public void delete(Long id) { repository.deleteById(id); }
    public Teacher getById(Long id) { return repository.findById(id).orElse(null); }
}