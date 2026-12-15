# Plateforme de place de marché multi-vendeurs

Application Java de bureau (Swing + JDBC + MySQL) réalisée en binôme à l'ISEP Diamniadio, 2026-2027.
Des vendeurs ouvrent une boutique et publient des offres sur un catalogue commun ; des clients recherchent, comparent et commandent ; un administrateur valide les boutiques et gère les catégories.

## Prérequis

| Outil | Version utilisée |
| --- | --- |
| JDK | 17 ou plus (développé avec le JDK 25, compilé en cible 17) |
| Maven | 3.9 ou plus |
| MySQL | 8.0 ou plus (testé avec MySQL 8.4 et 9.7) |

Dépendances (téléchargées par Maven) : `mysql-connector-j` 9.7.0, `junit-jupiter` 5.14.5 (tests). Aucune autre bibliothèque.

## Structure du dépôt

```
docs/                 diagrammes UML, modèle relationnel, résultats de performance
sql/schema.sql        création de la base (19 tables)
sql/index_perf.sql    index ajoutés pour la performance (J4), justifiés par EXPLAIN
place-de-marche/      projet Maven (pom.xml)
  src/main/java/sn/isep/marketplace/
    modele/   objets métier
    dao/      accès aux données (interface + implémentation JDBC)
    service/  règles de gestion et transactions
    ui/       écrans Swing
    util/     configuration, pool de connexions, cache, mots de passe, peuplement, injecteur
  src/test/   tests JUnit 5 des règles de gestion
```

## 1. Créer la base

Dans MySQL Workbench ou en ligne de commande, depuis la racine du dépôt :

```
mysql -u root -p < sql/schema.sql
mysql -u root -p place_de_marche < sql/index_perf.sql
```

`schema.sql` crée la base `place_de_marche`. `index_perf.sql` est facultatif mais conseillé (index de la recherche).

## 2. Configurer la connexion

Copier `place-de-marche/src/main/resources/config.properties.exemple` en `config.properties` dans le même dossier, puis mettre son mot de passe MySQL :

```
bd.url=jdbc:mysql://localhost:3306/place_de_marche?allowPublicKeyRetrieval=true&useSSL=false
bd.username=root
bd.password=VOTRE_MOT_DE_PASSE
bd.pool.taille=10
```

`bd.pool.taille` est facultatif (10 par défaut, 0 = sans pool). `config.properties` n'est pas versionné (`.gitignore`).

## 3. Remplir la base (données de test)

Le programme de peuplement **vide toute la base** puis crée 50 vendeurs avec leur boutique validée, 1 000 clients, 25 catégories, 20 000 produits, 50 000 offres et 10 000 commandes avec avis (environ 20 secondes).

```
cd place-de-marche
mvn compile exec:java "-Dexec.mainClass=sn.isep.marketplace.util.Peuplement"
```

## 4. Compiler, tester, lancer

Toutes les commandes se lancent dans le dossier `place-de-marche` :

| Action | Commande |
| --- | --- |
| Compiler | `mvn compile` |
| Tests JUnit | `mvn test` |
| Lancer l'application | `mvn compile exec:java "-Dexec.mainClass=sn.isep.marketplace.ui.Application"` |

Attention : `mvn test` vide la base configurée dans `config.properties`. Relancer le peuplement (étape 3) après les tests.

## 5. Comptes de test

Après le peuplement, tous les comptes ont le mot de passe `motdepasse1` :

| Rôle | Email |
| --- | --- |
| Administrateur | `admin@demo.sn` |
| Vendeur | `vendeur1@demo.sn` à `vendeur50@demo.sn` |
| Client | `client1@demo.sn` à `client1000@demo.sn` |

On peut aussi créer un compte depuis l'écran d'inscription (rôle client), puis demander l'ouverture d'une boutique.

## 6. Campagne de performance (J4)

```
mvn compile exec:java "-Dexec.mainClass=sn.isep.marketplace.util.Injecteur"
```

Sans argument, l'injecteur enchaîne peuplement, campagne AVANT (sans pool, cache ni index), peuplement, campagne APRÈS (environ 13 minutes). Pour une seule campagne : `"-Dexec.args=apres 300"` (ou `avant`). Résultats écrits dans `perf-avant.txt` et `perf-apres.txt`.

| Mesure (100 threads, 5 min) | Avant | Après | Cible |
| --- | --- | --- | --- |
| Recherche p95 | 21 841 ms | 403 ms | < 500 ms |
| Fiche produit p95 | 51 ms | 4 ms | < 200 ms |
| Erreurs / survente | 0 % / 0 | 0 % / 0 | 0 |

## Avancement par jalon

| Tag | Contenu |
| --- | --- |
| J1 | Cas d'utilisation, diagramme de classes, modèle relationnel, schema.sql, projet Maven |
| J2 | Modules A (comptes), B (boutiques), D (catalogue et stocks) ; module E (panier, commandes) commencé |
| J3 | Module C (recherche à facettes) ; modules F, G, H en cours |
| J4 | Peuplement, pool de connexions, cache, index, injecteur de charge, mesures |

## Répartition du travail

| Membre | Réalisé |
| --- | --- |
| Rokhaya Diouf (Racky733) | Diagrammes UML, schema.sql, projet Maven et dépôt ; modules A, B, C, D (modèle, DAO, services, écrans, tests RG-01, 02, 03, 07, 15) ; performance J4 ; rapport (parties correspondantes) |
| Jean (jvbisep) | Module E (panier, commandes) ; modules F (paiement, commissions), G (livraison, avis), H (tableau de bord vendeur, impression) : à compléter |
