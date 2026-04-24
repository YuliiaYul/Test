package com.example.crm.service;

import com.example.crm.model.GeneralFinance;
import com.example.crm.repository.GeneralFinanceRepository;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class GeneralFinanceService {

    public final GeneralFinanceRepository repository;

    public GeneralFinanceService(GeneralFinanceRepository repository){
        this.repository = repository;
    }

    public List <GeneralFinance> getAll(){
        return repository.findAll();
    }

    public GeneralFinance getById(Long id){
        return repository.findById(id).orElse(null);
    }

    public GeneralFinance save (GeneralFinance generalFinance){
        return repository.save(generalFinance);
    }

    public void delete(Long id){
        repository.deleteById(id);
    }
}
