-- V2__seed_data.sql
-- Sample data for local development and demos

INSERT INTO users (id, username, email) VALUES
    (1, 'alice', 'alice@example.com'),
    (2, 'bob', 'bob@example.com'),
    (3, 'carol', 'carol@example.com');

SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT MAX(id) FROM users));

INSERT INTO items (id, title, description) VALUES
    (1, 'Book A', 'A classic novel with mixed reviews'),
    (2, 'Book B', 'Technical handbook highly rated'),
    (3, 'Book C', 'New release without reviews yet'),
    (4, 'Book D', 'Popular title with excellent ratings'),
    (5, 'Book E', 'Average quality product');

SELECT setval(pg_get_serial_sequence('items', 'id'), (SELECT MAX(id) FROM items));

-- Book A: avg = (3 + 4) / 2 = 3.5
-- Book B: avg = (5 + 4.5 + 5) / 3 = 4.833...
-- Book C: no reviews -> avg = 0
-- Book D: avg = (5 + 5) / 2 = 5.0
-- Book E: avg = (2 + 3) / 2 = 2.5
INSERT INTO reviews (rating, comment, user_id, item_id) VALUES
    (3.0, 'Decent read', 1, 1),
    (4.0, 'Enjoyed it', 2, 1),
    (5.0, 'Excellent', 1, 2),
    (4.5, 'Very useful', 2, 2),
    (5.0, 'Must have', 3, 2),
    (5.0, 'Outstanding', 1, 4),
    (5.0, 'Loved it', 3, 4),
    (2.0, 'Not great', 2, 5),
    (3.0, 'Okay', 3, 5);
