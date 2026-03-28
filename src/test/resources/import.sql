INSERT INTO customer (id, name, address, mobile_number) VALUES (1, 'A', 'Address', '111111');
INSERT INTO dth_subs (id, customer_id, plan, is_active) VALUES (1, 1, 'UNLIMITED', TRUE);
INSERT INTO broadband (id, customer_id, plan, is_active) VALUES (1, 1, 'UNLIMITED', TRUE);
