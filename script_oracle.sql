-- ============================================================
-- PROJET : Gestion des Etudiants - Oracle
-- Fichier : script_oracle.sql
-- Base    : Oracle 11g XE (Docker: oracle11g / gvenzl/oracle-xe:11.2.0.2-slim)
-- Connexion : localhost:1521  |  SID: XE  |  Utilisateur: etudiant_app
-- ============================================================

-- ------------------------------------------------------------
-- 1) CREATION DE L'UTILISATEUR (a executer en tant que SYSTEM)
-- ------------------------------------------------------------
-- Remarque : l'utilisateur du projet est "etudiant_app".
-- Sur Oracle 11g XE (non multitenant), on le cree directement :

-- CREATE USER etudiant_app IDENTIFIED BY etudiant123;
-- GRANT CONNECT, RESOURCE, CREATE TABLE, CREATE SEQUENCE, UNLIMITED TABLESPACE TO etudiant_app;

-- ------------------------------------------------------------
-- 2) CREATION DE LA SEQUENCE + TABLE + TRIGGER (etudiant_app)
-- ------------------------------------------------------------
-- Remarque : Oracle 11g ne supporte pas "GENERATED AS IDENTITY".
-- On utilise une SEQUENCE + un TRIGGER pour generer l'ID automatiquement.
-- Le DDL ci-dessous correspond a la structure reelle stockee dans Oracle
-- (verifiee via USER_TAB_COLUMNS / USER_CONSTRAINTS / USER_TRIGGERS).

DROP TABLE etudiant PURGE;
DROP SEQUENCE etudiant_seq;

CREATE SEQUENCE etudiant_seq
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE TABLE etudiant (
    id               NUMBER          NOT NULL,
    nom              VARCHAR2(100)   NOT NULL,
    prenom           VARCHAR2(100),
    email            VARCHAR2(100),
    telephone        VARCHAR2(20),
    filiere          VARCHAR2(100),
    note             NUMBER(5,2),
    resultat         VARCHAR2(20),
    date_inscription DATE DEFAULT SYSDATE,
    CONSTRAINT pk_etudiant PRIMARY KEY (id)
);

CREATE OR REPLACE TRIGGER etudiant_bi
BEFORE INSERT ON etudiant
FOR EACH ROW
WHEN (NEW.id IS NULL)
BEGIN
    SELECT etudiant_seq.NEXTVAL INTO :NEW.id FROM dual;
END;
/

-- ------------------------------------------------------------
-- 3) INSERT UTILISE PAR LE PROGRAMME JAVA (JDBC PreparedStatement)
-- ------------------------------------------------------------
-- Cette requete est executee quand on clique sur le bouton "Enregistrer".
-- Les ? sont remplaces par les valeurs saisies dans le formulaire.
-- Le "resultat" est calcule par Java : Admis si note >= 10, sinon Ajourne.

-- INSERT INTO etudiant (nom, prenom, email, telephone, filiere, note, resultat)
-- VALUES (?, ?, ?, ?, ?, ?, ?);

-- Exemples concrets (donnees presentes dans la base) :
INSERT INTO etudiant (nom, prenom, email, telephone, filiere, note, resultat)
VALUES ('Benali', 'Ahmed', 'ahmed.benali@example.com', '0612345678', 'Informatique', 14.50, 'Admis');

INSERT INTO etudiant (nom, prenom, email, telephone, filiere, note, resultat)
VALUES ('El Amrani', 'Sara', 'sara.elamrani@example.com', '0698765432', 'Gestion', 8.00, 'Ajourne');

COMMIT;

-- ------------------------------------------------------------
-- 4) SELECT (verification / affichage)
-- ------------------------------------------------------------
-- Cette requete est executee au demarrage du programme et quand on clique "Actualiser".
-- (Dans Java : ORDER BY id DESC pour afficher les derniers en premier)

SELECT * FROM etudiant ORDER BY id;

-- Version utilisee dans le code Java :
-- SELECT id, nom, prenom, email, telephone, filiere, note, resultat,
--        TO_CHAR(date_inscription, 'YYYY-MM-DD HH24:MI:SS') AS dt
-- FROM etudiant ORDER BY id DESC;

-- ------------------------------------------------------------
-- 5) UPDATE (exemple - commente pour ne pas modifier les donnees)
-- ------------------------------------------------------------
-- UPDATE etudiant
-- SET note = 15.00,
--     resultat = 'Admis'
-- WHERE id = 1;
-- COMMIT;

-- ------------------------------------------------------------
-- 6) DELETE (exemple - commente pour ne pas supprimer les donnees)
-- ------------------------------------------------------------
-- Cette requete est executee quand on selectionne une ligne et on clique "Supprimer".
-- DELETE FROM etudiant WHERE id = ?;
--
-- Exemple concret (COMENTE / ne pas executer) :
-- DELETE FROM etudiant WHERE id = 3;
-- COMMIT;
