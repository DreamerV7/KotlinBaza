INSERT INTO access_users (username, password_hash, salt) VALUES
    ('alice', 'cc09a9884adc41d7d26fa39899c8e5da13330de003bcda215063c80730d6a16b', 'd05a3a4e-f6af-4436-976d-7e37094a9d7e'),
    ('bob', 'd392273a5272991bffa517fcec7eab0a3656b72b9dbacd2094ac5593cde107f6', 'b3faf95a-568f-43fd-93f9-e60ecb6d4392');

INSERT INTO access_resources (title, max_volume) VALUES
    ('A', 1000), ('A.B', 500), ('A.B.C', 100), ('A.B.D', 200),
    ('A.X', 300), ('B', 800), ('B.C', 150);

INSERT INTO access_permissions (user_id, resource_id, action)
SELECT u.id, r.id, grant_data.action
FROM (VALUES ('alice', 'A', 'read'), ('alice', 'A.B', 'write'), ('bob', 'A.B.C', 'execute'))
    AS grant_data(username, title, action)
JOIN access_users u ON u.username = grant_data.username
JOIN access_resources r ON r.title = grant_data.title;
