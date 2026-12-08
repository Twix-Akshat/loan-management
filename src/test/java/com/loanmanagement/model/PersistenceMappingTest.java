package com.loanmanagement.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import com.loanmanagement.TestDb;
import com.loanmanagement.config.JpaUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PersistenceMappingTest {

    @BeforeEach
    void clean() {
        TestDb.clean();
    }

    @AfterAll
    static void closeFactory() {
        JpaUtil.shutdown();
    }

    @Test
    void mapsClientLoanAndPaymentGraph() {
        Long loanId;

        EntityManager em = JpaUtil.createEntityManager();
        try {
            em.getTransaction().begin();
            Client client = new Client("Awa", "Traore", "awa@example.org", "76000000");
            em.persist(client);

            Loan loan = new Loan(new BigDecimal("500000.00"), new BigDecimal("8.50"),
                    12, LoanStatus.ACTIVE);
            client.addLoan(loan);
            em.persist(loan);

            Payment payment = new Payment(new BigDecimal("45000.00"),
                    LocalDate.of(2026, 1, 15), PaymentStatus.COMPLETED);
            loan.addPayment(payment);
            em.persist(payment);

            em.getTransaction().commit();
            loanId = loan.getId();
        } finally {
            em.close();
        }

        EntityManager reader = JpaUtil.createEntityManager();   // fresh persistence context
        try {
            Loan found = reader.find(Loan.class, loanId);
            assertNotNull(found);
            assertEquals(0, new BigDecimal("500000.00").compareTo(found.getAmount()));
            assertEquals(LoanStatus.ACTIVE, found.getStatus());
            assertEquals("awa@example.org", found.getClient().getEmail());
            assertEquals(1, found.getPayments().size());
            assertEquals(LocalDate.of(2026, 1, 15),
                    found.getPayments().get(0).getPaymentDate());

            Object raw = reader
                    .createNativeQuery("SELECT status FROM loans WHERE id = :id")
                    .setParameter("id", loanId).getSingleResult();
            assertEquals("ACTIVE", raw);   // EnumType.STRING stores the name, not an ordinal
        } finally {
            reader.close();
        }
    }
}
