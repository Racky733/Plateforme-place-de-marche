-- =====================================================================
-- J4 : index ajoutés pour la recherche à facettes, justifiés par EXPLAIN
-- À exécuter APRÈS schema.sql :  mysql -u root -p place_de_marche < index_perf.sql
-- (L'injecteur en mode « apres » les crée lui-même, et les retire en mode « avant ».)
-- Mesures faites sur la base peuplée (20 000 produits, 50 000 offres).
-- =====================================================================
USE place_de_marche;

-- 1) Filtre et facette « Marque »  (WHERE p.marque IN (...))
--    AVANT : produit  type=ALL  key=NULL                rows=19 397  -> lecture de TOUTE la table   94 ms
--    APRÈS : produit  type=ref  key=idx_produit_marque  rows=809     Using index                   2,5 ms
CREATE INDEX idx_produit_marque ON produit (marque);

-- 2) « Le produit a-t-il une offre active, d'une boutique validée, à tel prix, en stock ? »
--    Utilisé par TOUTES les recherches (EXISTS et jointure produit -> offre).
--    Index composite « couvrant » : il contient toutes les colonnes lues, MySQL n'ouvre plus la table offre.
--    AVANT : offre  type=ref  key=fk_offre_produit     Using where
--    APRÈS : offre  type=ref  key=idx_offre_recherche  Using index   (lecture de l'index seul)
CREATE INDEX idx_offre_recherche ON offre (produit_id, active, boutique_id, prix, stock_physique, stock_reserve);
-- L'index simple de la clé étrangère devient inutile (MySQL utilise idx_offre_recherche pour la FK).
-- Selon la version de MySQL, il porte un autre nom ou a déjà disparu : on ne le supprime pas ici.

-- 3) Facettes d'attributs (Couleur, Taille...) : jointure attribut_produit -> produit
--    AVANT : attribut_produit  key=fk_attribut_produit              (puis lecture de la table)
--    APRÈS : attribut_produit  key=idx_attribut_produit_nom_valeur  Using index
CREATE INDEX idx_attribut_produit_nom_valeur ON attribut_produit (produit_id, nom, valeur);

-- 4) Filtre « case cochée » : p.id IN (SELECT produit_id FROM attribut_produit WHERE nom = ? AND valeur IN (...))
--    On ajoute produit_id à la fin de l'index existant pour qu'il devienne couvrant.
--    AVANT : idx_attribut_nom_valeur (nom, valeur)              Extra = NULL         1,9 ms
--    APRÈS : idx_attribut_nom_valeur (nom, valeur, produit_id)  Extra = Using index  0,8 ms
DROP INDEX idx_attribut_nom_valeur ON attribut_produit;
CREATE INDEX idx_attribut_nom_valeur ON attribut_produit (nom, valeur, produit_id);

-- 5) Recherche texte : l'index FULLTEXT ft_produit_texte (nom, description) existe déjà dans schema.sql
--    EXPLAIN : produit  type=fulltext  key=ft_produit_texte  rows=1

-- 6) Pagination par curseur (keyset) : WHERE id < ? ORDER BY id DESC LIMIT 50
--    utilise la clé primaire (type=range) : pas besoin d'index supplémentaire.

ANALYZE TABLE produit, offre, attribut_produit;
