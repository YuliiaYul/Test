package com.example.crm.service;

import com.example.crm.model.Group;
import com.example.crm.repository.GroupRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GroupService {
    private final GroupRepository repository;
    public GroupService(GroupRepository repository) { this.repository = repository; }

    public List<Group> getAll() { return repository.findAll(); }
    public Group save(Group group) { return repository.save(group); }
    public void delete(Long id) { repository.deleteById(id); }
    public Group getById(Long id) { return repository.findById(id).orElse(null); }
}