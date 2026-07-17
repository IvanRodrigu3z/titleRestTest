-- Manual seed reference (Flyway V2 is the source of truth)

INSERT INTO users (username, email) VALUES
    ('alice', 'alice@example.com'),
    ('bob', 'bob@example.com'),
    ('carol', 'carol@example.com')
ON CONFLICT (username) DO NOTHING;

INSERT INTO items (title, description) VALUES
    ('Book A', 'A classic novel with mixed reviews'),
    ('Book B', 'Technical handbook highly rated'),
    ('Book C', 'New release without reviews yet'),
    ('Book D', 'Popular title with excellent ratings'),
    ('Book E', 'Average quality product')
ON CONFLICT DO NOTHING;
