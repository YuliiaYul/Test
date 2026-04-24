package com.example.crm.service;

import com.example.crm.model.Discipline;
import com.example.crm.repository.DisciplineRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DisciplineService {
    private final DisciplineRepository repository;

    public DisciplineService(DisciplineRepository repository) {
        this.repository = repository;
    }

    public List<Discipline> getAll() {
        return repository.findAll();
    }

    public void save(Discipline discipline) {
        repository.save(discipline);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}