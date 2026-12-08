package com.loanmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.loanmanagement.TestDb;
import com.loanmanagement.config.JpaUtil;
import com.loanmanagement.dao.impl.JpaClientDAO;
import com.loanmanagement.model.Client;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClientServiceTest {

    private final JpaClientDAO dao = new JpaClientDAO();
    private final ClientService service = new ClientService(dao);

    @BeforeEach
    void clean() {
        TestDb.clean();
    }

    @AfterAll
    static void closeFactory() {
        JpaUtil.shutdown();
    }

    @Test
    void registersClientAndAssignsId() {
        Client saved = service.registerClient(
                new Client("Awa", "Traore", "awa@example.org", "76000000"));

        assertNotNull(saved.getId());
        assertTrue(dao.findById(saved.getId()).isPresent());
    }

    @Test
    void normalizesEmail() {
        service.registerClient(new Client(" Awa ", "Traore", "  AWA@Example.ORG ", ""));

        Client stored = service.findAll().get(0);
        assertEquals("awa@example.org", stored.getEmail());
        assertEquals("Awa", stored.getFirstName());
        assertNull(stored.getPhone());
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> service.registerClient(
                new Client("", "Traore", "awa@example.org", null)));
        assertThrows(IllegalArgumentException.class, () -> service.registerClient(
                new Client("Awa", "", "awa@example.org", null)));
        assertThrows(IllegalArgumentException.class, () -> service.registerClient(
                new Client("Awa", "Traore", "not-an-email", null)));

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void rejectsDuplicateEmailWithPreCheck() {
        service.registerClient(new Client("Awa", "Traore", "awa@example.org", null));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.registerClient(
                        new Client("Fanta", "Keita", "awa@example.org", null)));
        assertEquals("Email already registered", ex.getMessage());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void databaseConstraintStopsDuplicateWhenPreCheckIsBypassed() {
        ClientService racyService = new ClientService(new JpaClientDAO() {
            @Override
            public Optional<Client> findByEmail(String email) {
                return Optional.empty();
            }
        });
        racyService.registerClient(new Client("Awa", "Traore", "awa@example.org", null));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> racyService.registerClient(
                        new Client("Fanta", "Keita", "awa@example.org", null)));
        assertEquals("Email already registered", ex.getMessage());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void dataSurvivesApplicationRestart() {
        service.registerClient(new Client("Awa", "Traore", "awa@example.org", null));
        service.registerClient(new Client("Moussa", "Diallo", "moussa@example.org", null));

        JpaUtil.shutdown();

        List<Client> reloaded = service.findAll();
        assertEquals(2, reloaded.size());
        assertEquals("Diallo", reloaded.get(0).getLastName());
    }
}
