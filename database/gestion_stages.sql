SET NAMES utf8mb4;
SET @jour = CURDATE();
SET @futur = GREATEST(DATE_ADD(@jour, INTERVAL 35 DAY), '2027-02-01');

CREATE TABLE `avancement` (
  `id` bigint(20) NOT NULL PRIMARY KEY,
  `date_declaration` date NOT NULL,
  `description` varchar(1000) NOT NULL,
  `stage_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `avancement_seq` (next_val bigint NOT NULL) ENGINE=InnoDB;
INSERT INTO `avancement_seq` VALUES (1001);

CREATE TABLE `entreprise` (
  `id` bigint(20) NOT NULL PRIMARY KEY,
  `adresse` varchar(200) NOT NULL,
  `email` varchar(100) NOT NULL,
  `nom` varchar(100) NOT NULL,
  `telephone` varchar(30) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `entreprise_seq` (next_val bigint NOT NULL) ENGINE=InnoDB;
INSERT INTO `entreprise_seq` VALUES (1001);

CREATE TABLE `etape_stage` (
  `id` bigint(20) NOT NULL PRIMARY KEY,
  `libelle` varchar(150) NOT NULL,
  `statut` enum('A_VALIDER','REFUSEE','VALIDEE') DEFAULT NULL,
  `stage_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `etape_stage_seq` (next_val bigint NOT NULL) ENGINE=InnoDB;
INSERT INTO `etape_stage_seq` VALUES (1001);

CREATE TABLE `livrable` (
  `id` bigint(20) NOT NULL PRIMARY KEY,
  `date_depot` date NOT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `lien` varchar(500) DEFAULT NULL,
  `titre` varchar(150) NOT NULL,
  `stage_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `livrable_seq` (next_val bigint NOT NULL) ENGINE=InnoDB;
INSERT INTO `livrable_seq` VALUES (1001);

CREATE TABLE `observation` (
  `id` bigint(20) NOT NULL PRIMARY KEY,
  `contenu` varchar(1000) NOT NULL,
  `date_observation` date NOT NULL,
  `recommandation` varchar(1000) DEFAULT NULL,
  `stage_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `observation_seq` (next_val bigint NOT NULL) ENGINE=InnoDB;
INSERT INTO `observation_seq` VALUES (1001);

CREATE TABLE `reunion_suivi` (
  `id` bigint(20) NOT NULL PRIMARY KEY,
  `compte_rendu` varchar(1000) DEFAULT NULL,
  `date_reunion` date NOT NULL,
  `sujet` varchar(150) NOT NULL,
  `stage_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `reunion_suivi_seq` (next_val bigint NOT NULL) ENGINE=InnoDB;
INSERT INTO `reunion_suivi_seq` VALUES (1001);

CREATE TABLE `stage` (
  `id` bigint(20) NOT NULL PRIMARY KEY,
  `date_debut` date NOT NULL,
  `date_fin` date NOT NULL,
  `statut` enum('ANNULE','APPROUVE','EN_COURS','PLANIFIE','TERMINE') DEFAULT NULL,
  `sujet` varchar(200) NOT NULL,
  `enseignant_id` bigint DEFAULT NULL,
  `entreprise_id` bigint(20) NOT NULL,
  `etudiant_id` bigint NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `stage_seq` (next_val bigint NOT NULL) ENGINE=InnoDB;
INSERT INTO `stage_seq` VALUES (1001);

CREATE TABLE `users` (
  `type_utilisateur` varchar(31) NOT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activated` bit(1) NOT NULL,
  `email` varchar(100) NOT NULL,
  `nom` varchar(60) NOT NULL,
  `password` varchar(100) DEFAULT NULL,
  `prenom` varchar(60) NOT NULL,
  `role` enum('ADMIN','ENSEIGNANT','ETUDIANT') NOT NULL,
  `specialite` varchar(100) DEFAULT NULL,
  `formation` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE stage ADD FOREIGN KEY (enseignant_id) REFERENCES users(id),
  ADD FOREIGN KEY (etudiant_id) REFERENCES users(id), ADD FOREIGN KEY (entreprise_id) REFERENCES entreprise(id);

ALTER TABLE avancement ADD FOREIGN KEY (stage_id) REFERENCES stage(id);
ALTER TABLE etape_stage ADD FOREIGN KEY (stage_id) REFERENCES stage(id);
ALTER TABLE livrable ADD FOREIGN KEY (stage_id) REFERENCES stage(id);
ALTER TABLE observation ADD FOREIGN KEY (stage_id) REFERENCES stage(id);
ALTER TABLE reunion_suivi ADD FOREIGN KEY (stage_id) REFERENCES stage(id);
INSERT INTO users (id,type_utilisateur,activated,email,nom,prenom,password,role,specialite,formation) VALUES
(1, 'ADMINISTRATEUR', b'1', 'admin.pedagogique@gmail.com', 'Pédagogique', 'Admin', '$2b$10$wsWxTPOXPvPHqr7uXqb9UevbsB6rTCTQmLuUBv2vXjnnT0ojAWuJW', 'ADMIN', NULL, NULL),
(2, 'ENSEIGNANT', b'1', 'amine.mansour@gmail.com', 'Mansour', 'Amine', '$2b$10$mvM0ayDfzqFqMaDMEdh4fOROepsJq6uBC0rrEdBUBmbSBFrNHgq4u', 'ENSEIGNANT', 'Génie logiciel', NULL),
(3, 'ENSEIGNANT', b'1', 'sonia.benali@gmail.com', 'Ben Ali', 'Sonia', '$2b$10$fGeti9L52TYjbknJEb6FUuROp9GObA8wIQ4VvvIHSpQtU7NENP0Eq', 'ENSEIGNANT', 'Génie logiciel', NULL),
(4, 'ENSEIGNANT', b'1', 'hadil.abdelkafi@gmail.com', 'Abdelkafi', 'Hadil', '$2b$10$.uZVNTS1UIxtbtnK4tO2yeeI9ZXX/tUUO88SAtgsu3DOUu.IGrmrO', 'ENSEIGNANT', 'Génie logiciel', NULL),
(5, 'ETUDIANT', b'1', 'lina.kacem@gmail.com', 'Kacem', 'Lina', '$2b$10$LTOkqeDlfMjcxZwlp7Fp9eJBbC8f7UKnJjCRY0L/zVT27Pg7jU.7.', 'ETUDIANT', NULL, 'Génie informatique'),
(6, 'ETUDIANT', b'1', 'youssef.trabelsi@gmail.com', 'Trabelsi', 'Youssef', '$2b$10$6uAlC5EwJMXVSO4zhIUKIexlAE8vWhkfDfV5Pwp6yiWLpyfZWlQrK', 'ETUDIANT', NULL, 'Génie informatique'),
(7, 'ETUDIANT', b'1', 'nour.salah@gmail.com', 'Salah', 'Nour', '$2b$10$3jtl1ekBJqXPGpMHkzpAcOWZfLfe2Pk.T4bcHW6XWSNlgU45k4Ww6', 'ETUDIANT', NULL, 'Génie informatique'),
(8, 'ENSEIGNANT', b'1', 'ahmed.bensalah@gmail.com', 'Ben Salah', 'Ahmed', '$2b$10$yJrm7RSVR1k/iFE0uQ4jFeEHCog1DmxNXsIFUvC6Q4Dn3XxWDvnpa', 'ENSEIGNANT', 'Génie logiciel', NULL),
(9, 'ETUDIANT', b'1', 'amal.jallouli@gmail.com', 'Jallouli', 'Amal', '$2b$10$YbfmT1/56jyZyCHsMUczCu6DlwNluv2uXCu48FOzxIRV8Bbw3qZbm', 'ETUDIANT', NULL, 'Génie informatique'),
(10, 'ETUDIANT', b'1', 'sara.mahjoub@gmail.com', 'Mahjoub', 'Sara', '$2b$10$774maD3Rfpnf7oyIErnEHOdzqOd92MyFzsUXxKllmwlSNbdY3reKm', 'ETUDIANT', NULL, 'Génie informatique'),
(11, 'ETUDIANT', b'1', 'adam.gharbi@gmail.com', 'Gharbi', 'Adam', '$2b$10$ohmEO7fMOoeXhofVSN0IpufZvBq7tHq6GXUc8mY4nOmvM37W4LMXW', 'ETUDIANT', NULL, 'Génie informatique'),
(12, 'ETUDIANT', b'1', 'ines.haddad@gmail.com', 'Haddad', 'Ines', '$2b$10$qrIrrbly9aqzc5uMd1RJDuDIkTbrf0LevTACsDL3CEDz0qn6b0ocO', 'ETUDIANT', NULL, 'Génie informatique'),
(13, 'ETUDIANT', b'1', 'rania.jaziri@gmail.com', 'Jaziri', 'Rania', '$2b$10$VUjHdesBlqgwlytSXdhszOS4Lz9pKEzkohU2XiX8PPmyH4hXyQMD2', 'ETUDIANT', NULL, 'Génie informatique'),
(14, 'ETUDIANT', b'0', 'omar.ayadi@gmail.com', 'Ayadi', 'Omar', '$2b$10$ZNSmo/KVE5YeUWNCwLbEQuR/StDW/hDh1Bxi730UtZjsCVV0NSI0m', 'ETUDIANT', NULL, 'Génie informatique'),
(15, 'ETUDIANT', b'1', 'sami.masmoudi@gmail.com', 'Masmoudi', 'Sami', '$2b$10$ZATo8Xn3zn8.uetbDoAaReiFdpeCybdVFLw2Urpe2FWKXrDig4gC2', 'ETUDIANT', NULL, 'Génie informatique');
INSERT INTO entreprise (id,nom,adresse,email,telephone) VALUES
(1,'Nova Informatique','Sfax','contact.nova@gmail.com','98123456'),
(2,'Tech Solutions','Tunis','contact.tech@gmail.com','+21622123456'),
(3,'Innovatech','Sfax','contact.innovatech@gmail.com','36123456');

INSERT INTO stage (id,sujet,date_debut,date_fin,statut,enseignant_id,entreprise_id,etudiant_id) VALUES
(1,'Application de suivi des demandes',@futur,DATE_ADD(@futur, INTERVAL 5 MONTH),'APPROUVE',2,1,5),
(2,'Gestion d''un catalogue de produits',@futur,DATE_ADD(@futur, INTERVAL 5 MONTH),'PLANIFIE',3,2,6),
(3,'Plateforme intelligente de suivi des stages',DATE_SUB(@jour,INTERVAL 15 DAY),DATE_ADD(@jour,INTERVAL 5 MONTH),'EN_COURS',8,3,9),
(4,'Gestion documentaire',DATE_SUB(@jour,INTERVAL 6 MONTH),DATE_SUB(@jour,INTERVAL 1 MONTH),'TERMINE',3,2,10),
(5,'Application mobile de gestion des interventions',DATE_SUB(@jour,INTERVAL 2 MONTH),DATE_ADD(@jour,INTERVAL 2 MONTH),'ANNULE',4,1,11),
(6,'Portail de gestion des demandes internes',@futur,DATE_ADD(@futur,INTERVAL 5 MONTH),'PLANIFIE',NULL,3,12),
(7,'Gestion numérique des dossiers étudiants',@jour,DATE_ADD(@jour,INTERVAL 5 MONTH),'APPROUVE',8,3,13),
(8,'Application de suivi des stocks',DATE_SUB(@jour,INTERVAL 4 MONTH),DATE_SUB(@jour,INTERVAL 1 DAY),'APPROUVE',4,1,15);

INSERT INTO etape_stage (id,libelle,statut,stage_id) VALUES
(1,'Cadrage du sujet','A_VALIDER',1),
(2,'Réalisation','A_VALIDER',1),
(3,'Finalisation','A_VALIDER',1),
(4,'Cadrage du sujet','A_VALIDER',2),
(5,'Réalisation','A_VALIDER',2),
(6,'Finalisation','A_VALIDER',2),
(7,'Cadrage du sujet','VALIDEE',3),
(8,'Réalisation','A_VALIDER',3),
(9,'Finalisation','A_VALIDER',3),
(10,'Cadrage du sujet','VALIDEE',4),
(11,'Réalisation','VALIDEE',4),
(12,'Finalisation','VALIDEE',4),
(13,'Cadrage du sujet','A_VALIDER',5),
(14,'Réalisation','A_VALIDER',5),
(15,'Finalisation','A_VALIDER',5),
(16,'Cadrage du sujet','A_VALIDER',6),
(17,'Réalisation','A_VALIDER',6),
(18,'Finalisation','A_VALIDER',6),
(19,'Cadrage du sujet','A_VALIDER',7),
(20,'Réalisation','A_VALIDER',7),
(21,'Finalisation','A_VALIDER',7),
(22,'Cadrage du sujet','A_VALIDER',8),
(23,'Réalisation','A_VALIDER',8),
(24,'Finalisation','A_VALIDER',8);
INSERT INTO observation (id,contenu,date_observation,recommandation,stage_id) VALUES
(1,'Le sujet est défini.',@jour,'Préparer la conception avant le développement.',1),
(2,'Le sujet est défini.',@jour,'Préparer la conception avant le développement.',2),
(3,'Analyse des besoins validée.',@jour,'Préparer les diagrammes UML.',3),
(4,'Stage terminé.',DATE_SUB(@jour, INTERVAL 1 MONTH),'Archiver les livrables.',4);
INSERT INTO reunion_suivi (id,compte_rendu,date_reunion,sujet,stage_id) VALUES
(1,'Présentation des objectifs et des livrables.',DATE_ADD(@futur, INTERVAL 9 DAY),'Réunion de lancement',1),
(2,'Présentation des objectifs et des livrables.',DATE_ADD(@futur, INTERVAL 9 DAY),'Réunion de lancement',2),
(3,'Validation du cahier des charges.',DATE_SUB(@jour, INTERVAL 7 DAY),'Première réunion de suivi',3),
(4,NULL,DATE_ADD(@jour, INTERVAL 7 DAY),'Prochaine réunion',3),
(5,'Bilan final.',DATE_SUB(@jour, INTERVAL 1 MONTH),'Réunion de clôture',4);
INSERT INTO avancement (id,date_declaration,description,stage_id) VALUES
(1,DATE_SUB(@jour,INTERVAL 10 DAY),'Analyse des besoins et cahier des charges terminés.',3),
(2,DATE_SUB(@jour,INTERVAL 2 DAY),'Développement du module de connexion terminé.',3),
(3,DATE_SUB(@jour,INTERVAL 1 MONTH),'Application finalisée.',4);
INSERT INTO livrable (id,date_depot,description,lien,titre,stage_id) VALUES
(1,DATE_SUB(@jour,INTERVAL 8 DAY),'Architecture et diagrammes UML.',NULL,'Rapport de conception',3),
(2,DATE_SUB(@jour,INTERVAL 3 DAY),'Cahier des charges du projet.',NULL,'Cahier des charges',3),
(3,DATE_SUB(@jour,INTERVAL 1 MONTH),'Rapport final.',NULL,'Rapport final',4);
