package com.example.camelapp.service;
import com.example.camelapp.dto.CustomerDto;
import com.example.camelapp.model.CustomerEntity;
import com.example.camelapp.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CustomerEntity saveIfNotExists(CustomerDto dto) {
        if (repository.existsByEmail(dto.getEmail())) {
            return repository.findAll()
                    .stream()
                    .filter(e -> e.getEmail().equals(dto.getEmail()))
                    .findFirst()
                    .orElseThrow();
        }

        CustomerEntity e = new CustomerEntity(dto.getName(), dto.getEmail(), dto.getPhone());
        return repository.save(e);
    }
}