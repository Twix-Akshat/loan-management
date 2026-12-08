package com.loanmanagement.service;

import com.loanmanagement.dao.ClientDAO;
import com.loanmanagement.model.Client;
import jakarta.persistence.PersistenceException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class ClientService {

    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final String UNIQUE_VIOLATION = "23505";

    private final ClientDAO clientDAO;

    public ClientService(ClientDAO clientDAO) {
        this.clientDAO = clientDAO;
    }

    public Client registerClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Client is required");
        }
        normalize(client);
        validate(client);

        if (clientDAO.findByEmail(client.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        try {
            return clientDAO.save(client);
        } catch (PersistenceException ex) {
            if (hasSqlState(ex, UNIQUE_VIOLATION)) {
                throw new IllegalArgumentException("Email already registered", ex);
            }
            throw ex;
        }
    }

    public List<Client> findAll() {
        return clientDAO.findAll();
    }

    private static void normalize(Client client) {
        client.setFirstName(clean(client.getFirstName()));
        client.setLastName(clean(client.getLastName()));
        client.setEmail(clean(client.getEmail()).toLowerCase(Locale.ROOT));
        String phone = clean(client.getPhone());
        client.setPhone(phone.isEmpty() ? null : phone);
    }

    private static void validate(Client client) {
        if (client.getFirstName().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (client.getLastName().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (client.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!EMAIL.matcher(client.getEmail()).matches()) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean hasSqlState(Throwable throwable, String state) {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && state.equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
