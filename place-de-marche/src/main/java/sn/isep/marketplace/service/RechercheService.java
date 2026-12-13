package sn.isep.marketplace.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

import sn.isep.marketplace.dao.CategorieDao;
import sn.isep.marketplace.dao.JdbcCategorieDao;
import sn.isep.marketplace.dao.JdbcRechercheDao;
import sn.isep.marketplace.dao.RechercheDao;
import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.CritereRecherche;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.ResultatRecherche;
import sn.isep.marketplace.util.Caches;
import sn.isep.marketplace.util.ConnexionBD;

public class RechercheService {

    public static final int TAILLE_PAGE_MAX = 50;

    private final ConnexionBD bd;
    private final RechercheDao rechercheDao;
    private final ConcurrentHashMap<String, Object> verrous = new ConcurrentHashMap<>();
    private final Semaphore calculsSimultanes = new Semaphore(Integer.getInteger("recherches.max", 10));
    private final CategorieDao categorieDao = new JdbcCategorieDao();

    public RechercheService(ConnexionBD bd) {
        this(bd, new JdbcRechercheDao());
    }

    // Permet à l'injecteur de mesurer l'ancienne version des requêtes (JdbcRechercheDaoAvant)
    public RechercheService(ConnexionBD bd, RechercheDao rechercheDao) {
        this.bd = bd;
        this.rechercheDao = rechercheDao;
    }

    /**
     * @param categoriesCochees les catégories cochées : leurs sous-catégories sont ajoutées automatiquement
     *                          (cocher « Électronique » trouve aussi les « Téléphones »).
     */
    public ResultatRecherche rechercher(CritereRecherche critere, List<Long> categoriesCochees) throws SQLException {
        if (critere.getPrixMin() != null && critere.getPrixMax() != null
                && critere.getPrixMin().compareTo(critere.getPrixMax()) > 0) {
            throw new OperationInterditeException("Le prix minimum doit être inférieur au prix maximum.");
        }
        if (critere.getPage() < 1) {
            critere.setPage(1);
        }
        if (critere.getTaillePage() < 1 || critere.getTaillePage() > TAILLE_PAGE_MAX) {
            critere.setTaillePage(TAILLE_PAGE_MAX);
        }
        if (categoriesCochees != null && !categoriesCochees.isEmpty()) {
            critere.setCategories(avecSousCategories(toutesLesCategories(), categoriesCochees));
        }
        // 1) Même recherche dans les 30 dernières secondes ? Réponse immédiate, sans toucher à MySQL.
        String cle = critere.cle();
        ResultatRecherche resultat = Caches.RECHERCHES.lire(cle);
        if (resultat != null) {
            return resultat;
        }
        // 2) Sinon, UN SEUL thread calcule cette recherche ; ceux qui demandent la même attendent
        //    son résultat au lieu de lancer 50 fois la même requête (« effet de meute » évité).
        Object nouveau = new Object();
        Object verrou = verrous.putIfAbsent(cle, nouveau);
        if (verrou == null) {
            verrou = nouveau;
        }
        synchronized (verrou) {
            resultat = Caches.RECHERCHES.lire(cle);       // calculée pendant qu'on attendait ?
            if (resultat == null) {
                // 3) Au plus 10 recherches calculées en même temps : elles sont lourdes, et si elles prenaient
                //    toutes les connexions du pool, les fiches produit et les commandes attendraient derrière.
                calculsSimultanes.acquireUninterruptibly();
                try (Connection c = bd.ouvrir()) {
                    resultat = rechercheDao.rechercher(c, critere);
                } finally {
                    calculsSimultanes.release();
                }
                Caches.RECHERCHES.mettre(cle, resultat);
            }
        }
        verrous.remove(cle, verrou);
        return resultat;
    }

    private List<Categorie> toutesLesCategories() throws SQLException {
        List<Categorie> categories = Caches.CATEGORIES.lire("toutes");
        if (categories == null) {
            try (Connection c = bd.ouvrir()) {
                categories = categorieDao.listerToutes(c);
            }
            Caches.CATEGORIES.mettre("toutes", categories);
        }
        return categories;
    }

    private List<Long> avecSousCategories(List<Categorie> toutes, List<Long> cochees) {
        List<Long> resultat = new ArrayList<>(cochees);
        boolean ajout = true;
        while (ajout) {
            ajout = false;
            for (Categorie cat : toutes) {
                if (cat.getParent() != null && resultat.contains(cat.getParent().getId())
                        && !resultat.contains(cat.getId())) {
                    resultat.add(cat.getId());
                    ajout = true;
                }
            }
        }
        return resultat;
    }
}
