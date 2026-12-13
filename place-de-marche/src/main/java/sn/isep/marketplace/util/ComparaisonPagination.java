package sn.isep.marketplace.util;

import java.sql.Connection;
import java.util.List;

import sn.isep.marketplace.dao.JdbcProduitDao;
import sn.isep.marketplace.dao.ProduitDao;
import sn.isep.marketplace.modele.Produit;

/*
 * J4 : compare LIMIT/OFFSET et la pagination par curseur (keyset) sur la liste des 20 000 produits.
 * On parcourt TOUTES les pages (50 produits par page) avec les deux méthodes et on mesure chaque page.
 */
public class ComparaisonPagination {

    static final int TAILLE = 50;

    public static void main(String[] args) throws Exception {
        ConnexionBD bd = ConnexionBD.depuisFichier("config.properties");
        ProduitDao dao = new JdbcProduitDao();
        try (Connection c = bd.ouvrir()) {
            dao.listerPage(c, 1, TAILLE);                  // échauffement
            System.out.println("Page      LIMIT/OFFSET     Keyset");

            long totalOffset = 0;
            long totalKeyset = 0;
            long dernierId = Long.MAX_VALUE;
            int page = 1;
            while (true) {
                long debut = System.nanoTime();
                List<Produit> parOffset = dao.listerPage(c, page, TAILLE);
                long dureeOffset = System.nanoTime() - debut;

                debut = System.nanoTime();
                List<Produit> parKeyset = dao.listerApres(c, dernierId, TAILLE);
                long dureeKeyset = System.nanoTime() - debut;

                if (parKeyset.isEmpty()) {
                    break;
                }
                // les deux méthodes doivent donner exactement les mêmes produits
                if (!parOffset.get(0).getId().equals(parKeyset.get(0).getId())) {
                    throw new IllegalStateException("Pages différentes à la page " + page);
                }
                totalOffset += dureeOffset;
                totalKeyset += dureeKeyset;
                if (page == 1 || page % 100 == 0) {
                    System.out.printf("%4d   %10.2f ms   %8.2f ms%n", page, dureeOffset / 1e6, dureeKeyset / 1e6);
                }
                dernierId = parKeyset.get(parKeyset.size() - 1).getId();
                page++;
            }
            System.out.printf("Total (%d pages) : LIMIT/OFFSET %.0f ms, keyset %.0f ms%n",
                    page - 1, totalOffset / 1e6, totalKeyset / 1e6);
        }
        System.exit(0);
    }
}
