-- FileName: src/main/resources/data.sql
-- admin can be created beacause it is the only one for whole system 
-- INSERT INTO roles (name) VALUES ('ADMIN');
INSERT INTO roles (name)
SELECT 'PATIENT' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'PATIENT');
INSERT INTO roles (name)
SELECT 'DOCTOR' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'DOCTOR');
