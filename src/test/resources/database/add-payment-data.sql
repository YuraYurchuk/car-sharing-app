INSERT INTO rentals (id, user_id, car_id, rental_date, return_date, actual_return_date)
VALUES (2, 2, 2, '2026-05-18 10:00:00', '2026-05-23 10:00:00', NULL);

INSERT INTO payments (id, rental_id, status, type, session_url, session_id, amount_to_pay)
VALUES (2, 2, 'PENDING', 'PAYMENT', 'https://example.com/session', 'sess_12345', 500.00);