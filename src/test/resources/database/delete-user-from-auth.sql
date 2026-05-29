SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM users_roles WHERE user_id = 3;
DELETE FROM users WHERE email IN ('login.user@example.com', 'new.user@example.com');
SET FOREIGN_KEY_CHECKS = 1;