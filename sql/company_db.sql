-- =====================================================================
-- Лабораторна робота №11. База даних "Компанія"
-- Таблиці: Відділи (departments), Співробітники (employees), Завдання (tasks)
-- Скрипт можна запускати повторно: він видаляє і створює таблиці заново.
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS company
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE company;

DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- Відділи
CREATE TABLE departments (
    department_id INT       NOT NULL,          -- Номер відділу
    name          CHAR(30)  NOT NULL,          -- Назва
    phone         CHAR(15)  NULL,              -- Телефон (необов'язковий)
    CONSTRAINT departments_pk PRIMARY KEY (department_id)
);

-- Співробітники
CREATE TABLE employees (
    employee_id   INT          NOT NULL AUTO_INCREMENT,  -- Номер співробітника
    last_name     VARCHAR(20)  NOT NULL,                 -- Прізвище
    first_name    VARCHAR(10)  NOT NULL,                 -- Ім'я
    position      VARCHAR(20)  NULL,                     -- Посада (необов'язкова)
    department_id INT          NOT NULL,                 -- Номер відділу (FK)
    CONSTRAINT employees_pk PRIMARY KEY (employee_id),
    CONSTRAINT departments_employees_fk FOREIGN KEY (department_id)
        REFERENCES departments (department_id)
);

-- Завдання
CREATE TABLE tasks (
    task_id       INT          NOT NULL AUTO_INCREMENT,  -- Номер завдання
    description   VARCHAR(50)  NOT NULL,                 -- Опис завдання
    employee_id   INT          NOT NULL,                 -- Номер співробітника (FK)
    CONSTRAINT tasks_pk PRIMARY KEY (task_id),
    CONSTRAINT employees_tasks_fk FOREIGN KEY (employee_id)
        REFERENCES employees (employee_id)
        ON DELETE CASCADE   -- при видаленні співробітника видаляються і його завдання
);

-- ---------------------------------------------------------------------
-- Наповнення даними
-- ---------------------------------------------------------------------
INSERT INTO departments (department_id, name, phone) VALUES
    (1, 'Розробка',        '044-200-10-01'),
    (2, 'Тестування',      '044-200-10-02'),
    (3, 'Бухгалтерія',     '044-200-10-03'),
    (4, 'Відділ кадрів',   NULL);

INSERT INTO employees (last_name, first_name, position, department_id) VALUES
    ('Коваленко',  'Олександр', 'Team Lead',          1),
    ('Шевчук',     'Марія',     'Java-розробник',     1),
    ('Бондаренко', 'Ігор',      'Java-розробник',     1),
    ('Ткаченко',   'Олена',     'Frontend-розробник', 1),
    ('Мельник',    'Андрій',    'QA-інженер',         2),
    ('Кравченко',  'Ірина',     'QA-інженер',         2),
    ('Олійник',    'Дмитро',    NULL,                 2),
    ('Поліщук',    'Наталія',   'Головний бухгалтер', 3),
    ('Лисенко',    'Тетяна',    'Бухгалтер',          3),
    ('Савченко',   'Юлія',      'HR-менеджер',        4);

INSERT INTO tasks (description, employee_id) VALUES
    ('Провести код-рев''ю модуля оплати',            1),
    ('Спланувати спринт на наступний тиждень',       1),
    ('Реалізувати REST API для замовлень',           2),
    ('Виправити помилку з кешуванням',               2),
    ('Написати unit-тести для сервісу звітів',       3),
    ('Оптимізувати запити до бази даних',            3),
    ('Зверстати сторінку профілю користувача',       4),
    ('Протестувати форму реєстрації',                5),
    ('Написати автотести для кошика',                5),
    ('Перевірити виправлення помилки з кешуванням',  6),
    ('Скласти тест-план для релізу 2.0',             6),
    ('Підготувати квартальний звіт',                 8),
    ('Нарахувати заробітну плату за грудень',        9),
    ('Провести співбесіду з кандидатом на QA',      10),
    ('Оновити посадові інструкції',                 10);
