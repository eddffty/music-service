INSERT INTO artists (id, created_at, updated_at, nickname, country, listeners_quantity, genre)
VALUES
    ('10000000-0000-4000-8000-000000000001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
     'The Weeknd', 'USA', 112000001, 'Pop'),
    ('10000000-0000-4000-8000-000000000002', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
     'тёмный принц', 'Russia', 750987, 'Rap'),
    ('10000000-0000-4000-8000-000000000003', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
     'Nirvana', 'USA', 35245602, 'Rock'),
    ('10000000-0000-4000-8000-000000000004', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
     'EsDeeKid', 'UK', 18502344, 'Rap');

-- тестовый пароль для обоих пользователей: Test12345!
INSERT INTO users (id, created_at, updated_at, username, email, password_hash)
VALUES
    ('20000000-0000-4000-8000-000000000001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
     'alice', 'alice@example.com',
     'pbkdf2_sha256$210000$ABEiM0RVZneImaq7zN3u/w==$ijL0JKYGMGtjo0NFMWZtWLS0ZqFh/FfLj36aX8+cJsg='),
    ('20000000-0000-4000-8000-000000000002', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
     'bob', 'bob@example.com',
     'pbkdf2_sha256$210000$/+7dzLuqmYh3ZlVEMyIRAA==$l2WY64Eie7R9moMtoftZgmC59lRmFPSm16aoCLfGLCM=');
