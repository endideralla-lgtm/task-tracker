INSERT INTO users (username, password) VALUES
    ('alice', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
    ('bob',   '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG');

INSERT INTO tasks (title, description, status, priority, due_date, created_at, user_id) VALUES
    ('Monthly Report', 'Prepare Q4 summary metrics', 'IN_PROGRESS', 'HIGH', CURRENT_DATE + INTERVAL '2 days', NOW(), 1),
    ('Code Review', 'Review pull requests for release', 'TODO', 'MEDIUM', CURRENT_DATE - INTERVAL '1 day', NOW(), 1),
    ('Architecture Docs', 'Document PostgreSQL & Docker setup', 'TODO', 'HIGH', CURRENT_DATE + INTERVAL '5 days', NOW(), 2);
