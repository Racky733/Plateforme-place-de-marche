package sn.isep.marketplace.util;

import java.util.List;

import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.modele.ResultatRecherche;
import sn.isep.marketplace.modele.ValeurFacette;

/*
 * Les 3 caches de l'application, partagés par tous les services.
 * Durées de vie choisies selon la fréquence de changement de la donnée :
 *  - catégories : changent très rarement (admin)                        -> 10 min
 *  - fiches produit (nom, description, attributs) : changent rarement    -> 5 min
 *  - résultats de recherche + facettes : les stocks et prix bougent      -> 30 s
 *  - offres d'un produit (prix, stock affiché) : idem                    -> 30 s
 *    (le stock affiché peut avoir 30 s de retard, mais la réservation relit toujours la base :
 *     aucune survente possible, RG-07)
 * En plus de la durée de vie, chaque modification vide le cache concerné (invalidation).
 */
public final class Caches {

    public static final Cache<List<Categorie>> CATEGORIES = new Cache<>("Catégories", 10 * 60_000, 10);
    public static final Cache<Produit> FICHES = new Cache<>("Fiches produit", 5 * 60_000, 25_000);
    public static final Cache<ResultatRecherche> RECHERCHES = new Cache<>("Recherches", 30_000, 2_000);
    // Comptages de facettes et nombre de résultats, rangés par requête SQL + paramètres :
    // « Samsung coché » et « Nike coché » ont la MÊME facette Marque (on l'exclut de son propre filtre),
    // et changer de page ou de tri ne change aucun comptage -> beaucoup de recherches les partagent.
    public static final Cache<List<ValeurFacette>> FACETTES = new Cache<>("Comptages de facettes", 30_000, 20_000);
    public static final Cache<Integer> TOTAUX = new Cache<>("Nombres de résultats", 30_000, 10_000);
    public static final Cache<List<Offre>> OFFRES = new Cache<>("Offres des produits", 30_000, 25_000);

    private Caches() {
    }

    // Une offre, une catégorie ou une boutique a changé : toutes les recherches sont à refaire
    public static void viderRecherches() {
        RECHERCHES.vider();
        FACETTES.vider();
        TOTAUX.vider();
    }

    public static void toutVider() {
        CATEGORIES.vider();
        FICHES.vider();
        OFFRES.vider();
        viderRecherches();
    }
}
