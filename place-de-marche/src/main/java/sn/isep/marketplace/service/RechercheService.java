package sn.isep.marketplace.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import sn.isep.marketplace.dao.CategorieDao;
import sn.isep.marketplace.dao.JdbcCategorieDao;
import sn.isep.marketplace.dao.JdbcRechercheDao;
import sn.isep.marketplace.dao.RechercheDao;
import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.CritereRecherche;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.ResultatRecherche;
import sn.isep.marketplace.util.ConnexionBD;

public class RechercheService {

    public static final int TAILLE_PAGE_MAX = 50;

    private final ConnexionBD bd;
    private final RechercheDao rechercheDao = new JdbcRechercheDao();
    private final CategorieDao categorieDao = new JdbcCategorieDao();

    public RechercheService(ConnexionBD bd) {
        this.bd = bd;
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
        try (Connection c = bd.ouvrir()) {
            if (categoriesCochees != null && !categoriesCochees.isEmpty()) {
                critere.setCategories(avecSousCategories(categorieDao.listerToutes(c), categoriesCochees));
            }
            return rechercheDao.rechercher(c, critere);
        }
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
