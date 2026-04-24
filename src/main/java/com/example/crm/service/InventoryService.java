package com.example.crm.service;

import com.example.crm.model.Inventory;
import com.example.crm.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InventoryService {
    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    // Уніфіковані назви методів
    public List<Inventory> getAll() {
        return repository.findAll();
    }

    public Inventory save(Inventory item) {
        return repository.save(item);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    // Необхідний для редагування через контекстне меню
    public Inventory getById(Long id) {
        return repository.findById(id).orElse(null);
    }
}