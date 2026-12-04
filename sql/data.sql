-- ============================================================================
-- BiblioJDBCL3 — Jeu de données initial (portable PostgreSQL 15+ & MySQL 8+)
-- 6 catégories, 12 auteurs, 30 livres, 15 étudiants, 22 emprunts (dont 4 retards)
-- ============================================================================

-- 1. Catégories (6)
INSERT INTO category (label) VALUES
('Informatique'),
('Mathématiques'),
('Littérature Africaine'),
('Sciences Économiques'),
('Physique'),
('Droit');

-- 2. Auteurs (12)
INSERT INTO author (last_name, first_name, nationality) VALUES
('Martin', 'Robert C.', 'Américaine'),
('Bloch', 'Joshua', 'Américaine'),
('Gamma', 'Erich', 'Suisse'),
('Cormen', 'Thomas H.', 'Américaine'),
('Grifone', 'Joseph', 'Française'),
('Diop', 'Cheikh Anta', 'Sénégalaise'),
('Kane', 'Cheikh Hamidou', 'Sénégalaise'),
('Diop', 'Birago', 'Sénégalaise'),
('Bâ', 'Mariama', 'Sénégalaise'),
('Blanchard', 'Olivier', 'Française'),
('Feynman', 'Richard', 'Américaine'),
('Chapus', 'René', 'Française');

-- 3. Livres (30) — available_copies cohérent avec les 12 emprunts en cours
INSERT INTO book (isbn, title, publication_year, publisher, page_count, total_copies, available_copies, category_id, author_id) VALUES
('978-0-13-235088-4', 'Clean Code', 2008, 'Prentice Hall', 464, 5, 3, 1, 1),
('978-0-13-468599-1', 'Effective Java', 2018, 'Addison-Wesley', 416, 3, 2, 1, 2),
('978-0-20-163361-0', 'Design Patterns (GoF)', 1994, 'Addison-Wesley', 395, 3, 2, 1, 3),
('978-0-13-449416-6', 'Clean Architecture', 2017, 'Prentice Hall', 432, 2, 1, 1, 1),
('978-0-26-204630-5', 'Introduction to Algorithms', 2022, 'MIT Press', 1312, 2, 0, 1, 4),
('978-0-13-708107-3', 'The Clean Coder', 2011, 'Prentice Hall', 256, 3, 3, 1, 1),
('978-0-32-133678-1', 'Java Puzzlers', 2005, 'Addison-Wesley', 312, 2, 2, 1, 2),
('978-0-26-251880-2', 'Algorithms Unlocked', 2013, 'MIT Press', 240, 3, 3, 1, 4),
('978-2-36-493120-1', 'Algèbre linéaire L1-L2', 2015, 'Cépaduès', 440, 4, 4, 2, 5),
('978-2-36-493541-4', 'Algèbre linéaire L3', 2018, 'Cépaduès', 512, 4, 3, 2, 5),
('978-2-36-493712-8', 'Analyse réelle approfondie', 2019, 'Cépaduès', 380, 3, 3, 2, 5),
('978-2-36-493899-6', 'Probabilités et Statistiques', 2020, 'Cépaduès', 360, 3, 3, 2, 5),
('978-0-26-203384-8', 'Mathématiques discrètes pour l''informatique', 2016, 'Dunod', 490, 2, 2, 2, 4),
('978-2-70-870356-8', 'Nations nègres et culture', 1954, 'Présence Africaine', 572, 4, 3, 3, 6),
('978-2-26-403693-3', 'L''Aventure ambiguë', 1961, 'Julliard', 192, 3, 2, 3, 7),
('978-2-70-870091-8', 'Antériorité des civilisations nègres', 1967, 'Présence Africaine', 300, 3, 3, 3, 6),
('978-2-70-870394-0', 'Civilisation ou Barbarie', 1981, 'Présence Africaine', 526, 2, 2, 3, 6),
('978-2-70-870033-8', 'Les Contes d''Amadou Koumba', 1947, 'Présence Africaine', 188, 4, 4, 3, 8),
('978-2-72-360430-7', 'Une si longue lettre', 1979, 'Nouvelles Éditions Africaines', 165, 5, 5, 3, 9),
('978-2-32-600245-6', 'Macroéconomie', 2021, 'Pearson', 620, 3, 2, 4, 10),
('978-2-32-600110-7', 'Macroéconomie avancée', 2019, 'Pearson', 540, 2, 2, 4, 10),
('978-2-32-600390-3', 'Politique économique contemporaine', 2023, 'Pearson', 410, 3, 3, 4, 10),
('978-2-70-870412-1', 'Les fondements économiques d''un État fédéral', 1974, 'Présence Africaine', 160, 2, 2, 4, 6),
('978-2-10-079801-8', 'Le Cours de physique : Mécanique', 2019, 'Dunod', 480, 4, 4, 5, 11),
('978-2-10-079802-5', 'Le Cours de physique : Mécanique quantique', 2019, 'Dunod', 520, 3, 2, 5, 11),
('978-2-10-079803-2', 'Le Cours de physique : Électromagnétisme', 2020, 'Dunod', 460, 3, 3, 5, 11),
('978-2-10-079804-9', 'Lumière et matière', 2015, 'Points Sciences', 210, 4, 4, 5, 11),
('978-2-70-761230-4', 'Droit administratif général Tome 1', 2018, 'Montchrestien', 1420, 3, 3, 6, 12),
('978-2-70-761231-1', 'Droit administratif général Tome 2', 2018, 'Montchrestien', 810, 2, 2, 6, 12),
('978-2-70-761232-8', 'Droit du contentieux administratif', 2020, 'Montchrestien', 1540, 2, 2, 6, 12);

-- 4. Étudiants (15)
INSERT INTO student (student_number, last_name, first_name, email, program, level) VALUES
('ISI-2024-001', 'Ndiaye', 'Aminata', 'aminata.ndiaye@isi.sn', 'Génie Logiciel', 'L3'),
('ISI-2024-002', 'Fall', 'Moussa', 'moussa.fall@isi.sn', 'Réseaux & Systèmes', 'L3'),
('ISI-2024-003', 'Sow', 'Fatou', 'fatou.sow@isi.sn', 'IA & Data Science', 'M1'),
('ISI-2024-004', 'Diallo', 'Ibrahima', 'ibrahima.diallo@isi.sn', 'Génie Logiciel', 'L2'),
('ISI-2024-005', 'Ba', 'Ousmane', 'ousmane.ba@isi.sn', 'Sécurité Informatique', 'M2'),
('ISI-2024-006', 'Sarr', 'Awa', 'awa.sarr@isi.sn', 'Mathématiques Appliquées', 'L3'),
('ISI-2024-007', 'Diagne', 'Mamadou', 'mamadou.diagne@isi.sn', 'Lettres Modernes', 'L2'),
('ISI-2024-008', 'Sy', 'Mariama', 'mariama.sy@isi.sn', 'Sciences Économiques', 'L3'),
('ISI-2024-009', 'Gueye', 'Cheikh', 'cheikh.gueye@isi.sn', 'Finance & Gestion', 'M1'),
('ISI-2024-010', 'Faye', 'Ndèye', 'ndeye.faye@isi.sn', 'Physique Appliquée', 'L3'),
('ISI-2024-011', 'Cissé', 'Abdoulaye', 'abdoulaye.cisse@isi.sn', 'Droit Public', 'L1'),
('ISI-2024-012', 'Mbaye', 'Khady', 'khady.mbaye@isi.sn', 'Génie Logiciel', 'L1'),
('ISI-2024-013', 'Seck', 'Modou', 'modou.seck@isi.sn', 'Réseaux & Systèmes', 'L2'),
('ISI-2024-014', 'Thiam', 'Coumba', 'coumba.thiam@isi.sn', 'IA & Data Science', 'M2'),
('ISI-2024-015', 'Touré', 'Lamine', 'lamine.toure@isi.sn', 'Génie Logiciel', 'L3');

-- 5. Emprunts (22)
-- 5a. Emprunts déjà rendus (10)
INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) VALUES
(1, 2, '2026-09-01', '2026-09-15', '2026-09-14', 0),
(1, 5, '2026-09-20', '2026-10-04', '2026-10-07', 300),
(2, 1, '2026-09-10', '2026-09-24', '2026-09-22', 0),
(3, 14, '2026-09-15', '2026-09-29', '2026-09-28', 0),
(4, 1, '2026-10-01', '2026-10-15', '2026-10-12', 0),
(5, 19, '2026-10-05', '2026-10-19', '2026-10-24', 500),
(6, 9, '2026-10-10', '2026-10-24', '2026-10-20', 0),
(7, 15, '2026-10-12', '2026-10-26', '2026-10-25', 0),
(11, 28, '2026-10-18', '2026-11-01', '2026-10-30', 0),
(12, 1, '2026-10-20', '2026-11-03', '2026-11-02', 0);

-- 5b. Emprunts en cours dans les délais (8)
-- Note: student 3 atteint 3 emprunts en cours (permet de tester la règle < 3)
INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) VALUES
(1, 1, '2026-12-01', '2027-01-15', NULL, 0),
(3, 2, '2026-12-01', '2027-01-15', NULL, 0),
(3, 3, '2026-12-02', '2027-01-16', NULL, 0),
(3, 4, '2026-12-03', '2027-01-17', NULL, 0),
(4, 5, '2026-12-01', '2027-01-15', NULL, 0),
(6, 10, '2026-12-02', '2027-01-16', NULL, 0),
(7, 14, '2026-12-03', '2027-01-17', NULL, 0),
(10, 25, '2026-12-03', '2027-01-17', NULL, 0);

-- 5c. Emprunts en cours EN RETARD (4) — due_date < CURRENT_DATE
-- Note: book 5 tombe à 0 exemplaire disponible ; student 2 est en retard
INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty) VALUES
(5, 1, '2026-11-05', '2026-11-19', NULL, 0),
(2, 5, '2026-11-08', '2026-11-22', NULL, 0),
(8, 15, '2026-11-10', '2026-11-24', NULL, 0),
(9, 20, '2026-11-12', '2026-11-26', NULL, 0);
