-- Sample data for manual checks (do not load into the test database)
INSERT INTO clients (first_name, last_name, email, phone) VALUES
    ('Awa', 'Traore', 'awa@example.org', '76000000'),
    ('Moussa', 'Diallo', 'moussa@example.org', '77000000');

INSERT INTO loans (client_id, amount, interest_rate, duration_months, status) VALUES
    (1, 500000.00, 8.50, 12, 'ACTIVE'),
    (1, 250000.00, 7.00, 6, 'PENDING'),
    (2, 300000.00, 9.00, 10, 'ACTIVE');

INSERT INTO payments (loan_id, amount, payment_date, status) VALUES
    (1, 45000.00, '2026-01-15', 'COMPLETED'),
    (1, 45000.00, '2026-02-15', 'PENDING'),
    (3, 33000.00, '2026-02-01', 'COMPLETED');