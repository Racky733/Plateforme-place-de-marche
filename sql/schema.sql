
SET NAMES utf8mb4;
DROP DATABASE IF EXISTS place_de_marche;
CREATE DATABASE place_de_marche CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE place_de_marche;

-- ---------------------------------------------------------------------
-- Module A : comptes et boutiques
-- ---------------------------------------------------------------------

CREATE TABLE utilisateur (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom               VARCHAR(100) NOT NULL,
  email             VARCHAR(150) NOT NULL UNIQUE,                 -- EF-01 : e-mail unique
  mot_de_passe_hash VARCHAR(255) NOT NULL,                        -- RG-15 : jamais en clair
  sel               VARCHAR(64)  NOT NULL,                        -- RG-15
  telephone         VARCHAR(20),
  role              ENUM('CLIENT','VENDEUR','ADMIN') NOT NULL DEFAULT 'CLIENT',
  date_inscription  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Composition Utilisateur ◆ Adresse : supprimer l'utilisateur supprime ses adresses
CREATE TABLE adresse (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  libelle        VARCHAR(50),
  rue            VARCHAR(200) NOT NULL,
  ville          VARCHAR(100) NOT NULL,
  pays           VARCHAR(100) NOT NULL DEFAULT 'Sénégal',
  telephone      VARCHAR(20),
  par_defaut     BOOLEAN NOT NULL DEFAULT FALSE,                    -- EF-04
  CONSTRAINT fk_adresse_utilisateur FOREIGN KEY (utilisateur_id)
    REFERENCES utilisateur(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Utilisateur 1 -- 0..1 Boutique : UNIQUE empêche deux boutiques pour un même utilisateur
CREATE TABLE boutique (
  id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id          BIGINT NOT NULL UNIQUE,
  nom                     VARCHAR(100) NOT NULL,
  description             TEXT,
  coordonnees_reversement VARCHAR(255) NOT NULL,                  -- EF-02
  statut                  ENUM('EN_ATTENTE','VALIDEE','SUSPENDUE','REJETEE')
                          NOT NULL DEFAULT 'EN_ATTENTE',           -- EF-03, RG-01
  taux_commission         DECIMAL(5,4) NULL,                       -- RG-08 : NULL = taux de la catégorie
  date_creation           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_boutique_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  CONSTRAINT ck_boutique_taux CHECK (taux_commission IS NULL OR taux_commission BETWEEN 0 AND 1)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Module B : catalogue
-- ---------------------------------------------------------------------

-- Auto-association (agrégation) : parent_id pointe vers la même table.
-- NULL = catégorie racine. ON DELETE SET NULL : la sous-catégorie survit à son parent.
CREATE TABLE categorie (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom             VARCHAR(100) NOT NULL,
  parent_id       BIGINT NULL,
  taux_commission DECIMAL(5,4) NULL,                               -- RG-08
  CONSTRAINT fk_categorie_parent FOREIGN KEY (parent_id)
    REFERENCES categorie(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE produit (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  categorie_id  BIGINT NOT NULL,
  nom           VARCHAR(200) NOT NULL,
  description   TEXT,
  marque        VARCHAR(100),
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,       -- tri « nouveauté » (EF-12)
  CONSTRAINT fk_produit_categorie FOREIGN KEY (categorie_id) REFERENCES categorie(id),
  FULLTEXT INDEX ft_produit_texte (nom, description)               -- EF-09 : recherche plein texte
) ENGINE=InnoDB;

-- Composition Produit ◆ AttributProduit (couleur, taille…), utilisée par les facettes (EF-10, EF-11)
CREATE TABLE attribut_produit (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  produit_id BIGINT NOT NULL,
  nom        VARCHAR(50)  NOT NULL,
  valeur     VARCHAR(100) NOT NULL,
  CONSTRAINT fk_attribut_produit FOREIGN KEY (produit_id)
    REFERENCES produit(id) ON DELETE CASCADE,
  INDEX idx_attribut_nom_valeur (nom, valeur)                      -- comptage des facettes
) ENGINE=InnoDB;

-- Offre : « telle boutique vend tel produit, à tel prix, avec tel stock » (EF-07)
CREATE TABLE offre (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  produit_id      BIGINT NOT NULL,
  boutique_id     BIGINT NOT NULL,
  prix            DECIMAL(12,2) NOT NULL,
  etat            ENUM('NEUF','OCCASION') NOT NULL DEFAULT 'NEUF',
  stock_physique  INT NOT NULL DEFAULT 0,
  stock_reserve   INT NOT NULL DEFAULT 0,                          -- EF-14
  seuil_alerte    INT NOT NULL DEFAULT 5,                          -- EF-15
  active          BOOLEAN NOT NULL DEFAULT TRUE,                   -- EF-08
  version         INT NOT NULL DEFAULT 0,                          -- RG-07 : verrouillage optimiste
  CONSTRAINT fk_offre_produit  FOREIGN KEY (produit_id)  REFERENCES produit(id),
  CONSTRAINT fk_offre_boutique FOREIGN KEY (boutique_id) REFERENCES boutique(id),
  CONSTRAINT uq_offre_boutique_produit_etat UNIQUE (boutique_id, produit_id, etat),   -- RG-02
  CONSTRAINT ck_offre_prix  CHECK (prix > 0),
  CONSTRAINT ck_offre_stock CHECK (stock_reserve >= 0 AND stock_physique >= stock_reserve)  -- RG-03
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Module D : stocks
-- ---------------------------------------------------------------------

-- Composition Offre ◆ MouvementStock : l'historique appartient à l'offre (EF-13)
CREATE TABLE mouvement_stock (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  offre_id       BIGINT NOT NULL,
  type           ENUM('ENTREE','SORTIE','RESERVATION','LIBERATION','AJUSTEMENT') NOT NULL,
  quantite       INT NOT NULL,
  date_mouvement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  motif          VARCHAR(255),
  CONSTRAINT fk_mouvement_offre FOREIGN KEY (offre_id)
    REFERENCES offre(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Module E : panier et commandes
-- ---------------------------------------------------------------------

-- Utilisateur 1 -- 0..1 Panier
CREATE TABLE panier (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id   BIGINT NOT NULL UNIQUE,
  date_mise_a_jour DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_panier_utilisateur FOREIGN KEY (utilisateur_id)
    REFERENCES utilisateur(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Composition Panier ◆ LignePanier ; une même offre n'apparaît qu'une fois par panier
CREATE TABLE ligne_panier (
  id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  panier_id BIGINT NOT NULL,
  offre_id  BIGINT NOT NULL,
  quantite  INT NOT NULL,
  CONSTRAINT fk_ligne_panier_panier FOREIGN KEY (panier_id)
    REFERENCES panier(id) ON DELETE CASCADE,
  CONSTRAINT fk_ligne_panier_offre FOREIGN KEY (offre_id) REFERENCES offre(id),
  CONSTRAINT uq_ligne_panier UNIQUE (panier_id, offre_id),
  CONSTRAINT ck_ligne_panier_quantite CHECK (quantite > 0)
) ENGINE=InnoDB;

CREATE TABLE commande (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  numero          VARCHAR(30) NOT NULL UNIQUE,                     -- imprimé sur la facture (EF-33)
  utilisateur_id  BIGINT NOT NULL,
  adresse_id      BIGINT NOT NULL,                                 -- adresse de livraison
  date_creation   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  date_expiration DATETIME NOT NULL,                               -- RG-06 : création + 15 min
  statut          ENUM('EN_ATTENTE','PAYEE','EN_COURS','LIVREE','ANNULEE','EXPIREE')
                  NOT NULL DEFAULT 'EN_ATTENTE',
  montant_total   DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_commande_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  CONSTRAINT fk_commande_adresse     FOREIGN KEY (adresse_id)     REFERENCES adresse(id),
  INDEX idx_commande_expiration (statut, date_expiration)          -- RG-06 : trouver vite les commandes à expirer
) ENGINE=InnoDB;

-- Composition Commande ◆ SousCommande : une sous-commande par boutique (EF-17)
CREATE TABLE sous_commande (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  commande_id BIGINT NOT NULL,
  boutique_id BIGINT NOT NULL,
  statut      ENUM('EN_ATTENTE','PAYEE','EN_PREPARATION','EXPEDIEE','LIVREE','ANNULEE')
              NOT NULL DEFAULT 'EN_ATTENTE',                       -- RG-13
  sous_total  DECIMAL(12,2) NOT NULL DEFAULT 0,
  commission  DECIMAL(12,2) NOT NULL DEFAULT 0,
  montant_net DECIMAL(12,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_sous_commande_commande FOREIGN KEY (commande_id)
    REFERENCES commande(id) ON DELETE CASCADE,
  CONSTRAINT fk_sous_commande_boutique FOREIGN KEY (boutique_id) REFERENCES boutique(id),
  CONSTRAINT uq_sous_commande_par_vendeur UNIQUE (commande_id, boutique_id)   -- EF-17
) ENGINE=InnoDB;

-- Composition SousCommande ◆ LigneCommande ; le prix et le taux sont COPIÉS (RG-05, RG-08)
CREATE TABLE ligne_commande (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  sous_commande_id BIGINT NOT NULL,
  offre_id         BIGINT NOT NULL,
  quantite         INT NOT NULL,
  prix_unitaire    DECIMAL(12,2) NOT NULL,                         -- RG-05 : prix figé
  taux_commission  DECIMAL(5,4)  NOT NULL,                         -- RG-08 : taux appliqué
  commission       DECIMAL(12,2) NOT NULL,                         -- RG-09
  montant_net      DECIMAL(12,2) NOT NULL,                         -- RG-09
  CONSTRAINT fk_ligne_commande_sous_commande FOREIGN KEY (sous_commande_id)
    REFERENCES sous_commande(id) ON DELETE CASCADE,
  CONSTRAINT fk_ligne_commande_offre FOREIGN KEY (offre_id) REFERENCES offre(id),
  CONSTRAINT ck_ligne_commande_quantite CHECK (quantite > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Module F : paiement et commissions
-- ---------------------------------------------------------------------

-- Une seule ligne : le taux par défaut de la plateforme (RG-08 : 10 %)
CREATE TABLE parametres_plateforme (
  id                     TINYINT PRIMARY KEY DEFAULT 1,
  taux_commission_defaut DECIMAL(5,4) NOT NULL DEFAULT 0.1000,
  CONSTRAINT ck_parametres_une_ligne CHECK (id = 1)
) ENGINE=InnoDB;
INSERT INTO parametres_plateforme (id, taux_commission_defaut) VALUES (1, 0.1000);

-- Commande 1 -- 0..* Paiement ; transaction_id UNIQUE garantit l'idempotence (RG-10)
CREATE TABLE paiement (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  commande_id       BIGINT NOT NULL,
  transaction_id    VARCHAR(100) NOT NULL UNIQUE,
  montant           DECIMAL(12,2) NOT NULL,
  statut            ENUM('INITIE','REUSSI','ECHOUE','REMBOURSE') NOT NULL DEFAULT 'INITIE',
  date_creation     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  date_confirmation DATETIME NULL,
  CONSTRAINT fk_paiement_commande FOREIGN KEY (commande_id) REFERENCES commande(id)
) ENGINE=InnoDB;

-- Paiement 1 -- 0..1 Remboursement (EF-24)
CREATE TABLE remboursement (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  paiement_id        BIGINT NOT NULL UNIQUE,
  montant            DECIMAL(12,2) NOT NULL,
  date_remboursement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_remboursement_paiement FOREIGN KEY (paiement_id) REFERENCES paiement(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Module G : livraison et avis
-- ---------------------------------------------------------------------

-- SousCommande 1 -- 0..1 Expedition (EF-25)
CREATE TABLE expedition (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  sous_commande_id BIGINT NOT NULL UNIQUE,
  transporteur     VARCHAR(100) NOT NULL,
  numero_suivi     VARCHAR(100) NOT NULL UNIQUE,
  date_creation    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_expedition_sous_commande FOREIGN KEY (sous_commande_id) REFERENCES sous_commande(id)
) ENGINE=InnoDB;

-- Composition Expedition ◆ EvenementSuivi (EF-26)
CREATE TABLE evenement_suivi (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  expedition_id BIGINT NOT NULL,
  statut        ENUM('PREPAREE','EXPEDIEE','EN_TRANSIT','LIVREE','ECHEC') NOT NULL,
  date_heure    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  lieu          VARCHAR(100),
  CONSTRAINT fk_evenement_expedition FOREIGN KEY (expedition_id)
    REFERENCES expedition(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- LigneCommande 1 -- 0..1 Avis : UNIQUE = un seul avis par ligne (RG-14)
CREATE TABLE avis (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id    BIGINT NOT NULL,
  ligne_commande_id BIGINT NOT NULL UNIQUE,
  note              TINYINT NOT NULL,
  commentaire       TEXT,
  date_avis         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_avis_utilisateur    FOREIGN KEY (utilisateur_id)    REFERENCES utilisateur(id),
  CONSTRAINT fk_avis_ligne_commande FOREIGN KEY (ligne_commande_id) REFERENCES ligne_commande(id),
  CONSTRAINT ck_avis_note CHECK (note BETWEEN 1 AND 5)              -- EF-28
) ENGINE=InnoDB;
