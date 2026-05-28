INSERT INTO users (id, email, first_name, last_name, password)
VALUES (2, 'john.doe@example.com', 'John', 'Doe', 'password123');

INSERT INTO users_roles (user_id, role_id)
VALUES (2, 2);