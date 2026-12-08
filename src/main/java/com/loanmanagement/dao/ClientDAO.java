package com.loanmanagement.dao;

import com.loanmanagement.model.Client;
import java.util.List;
import java.util.Optional;

public interface ClientDAO {
    Client save(Client client);

    Optional<Client> findById(Long id);

    List<Client> findAll();

    Optional<Client> findByEmail(String email);

    Client update(Client client);

    void deleteById(Long id);
}
