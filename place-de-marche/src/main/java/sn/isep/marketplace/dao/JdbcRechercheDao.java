package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import sn.isep.marketplace.modele.CritereRecherche;
import sn.isep.marketplace.modele.ProduitTrouve;
import sn.isep.marketplace.modele.ResultatRecherche;
import sn.isep.marketplace.modele.ValeurFacette;
import sn.isep.marketplace.util.Caches;

/**
 * Recherche à facettes (EF-09 à EF-12).
 * Un produit est trouvé s'il a au moins une offre active, d'une boutique validée, qui respecte les filtres.
 * Chaque facette est comptée avec tous les filtres SAUF le sien : on peut ainsi cocher plusieurs
 * valeurs d'une même facette (Samsung OU Apple) sans que les autres valeurs tombent à 0.
 */
public class JdbcRechercheDao implements RechercheDao {

    // Forme « jointure » : une ligne par offre (utile quand on a besoin des offres : prix min, vendeurs)
    private static final String FROM =
            " FROM produit p"
            + " JOIN offre o ON o.produit_id = p.id AND o.active = TRUE"
            + " JOIN boutique b ON b.id = o.boutique_id AND b.statut = 'VALIDEE'";

    // Forme « EXISTS » : une ligne par produit, MySQL s'arrête dès qu'il trouve UNE offre valable.
    // Plus rapide pour compter des produits (plus besoin de COUNT(DISTINCT ...)) - optimisation J4.
    private static final String EXISTE_OFFRE =
            " AND EXISTS (SELECT 1 FROM offre o JOIN boutique b ON b.id = o.boutique_id AND b.statut = 'VALIDEE'"
            + " WHERE o.produit_id = p.id AND o.active = TRUE";

    private static final String MATCH = "MATCH(p.nom, p.description) AGAINST (? IN BOOLEAN MODE)";

    @Override
    public ResultatRecherche rechercher(Connection c, CritereRecherche critere) throws SQLException {
        ResultatRecherche resultat = new ResultatRecherche();
        resultat.setTotal(compterProduits(c, critere));
        resultat.setProduits(listerProduits(c, critere));

        resultat.getFacettes().put(FACETTE_CATEGORIE, facetteCategories(c, critere));
        resultat.getFacettes().put(FACETTE_MARQUE, facetteMarques(c, critere));
        resultat.getFacettes().put(FACETTE_VENDEUR, facetteVendeurs(c, critere));
        facettesAttributs(c, critere, resultat.getFacettes());
        return resultat;
    }

    // ---------- Résultats ----------

    private int compterProduits(Connection c, CritereRecherche critere) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM produit p" + whereExiste(critere, null, params);
        String cle = sql + params;
        Integer total = Caches.TOTAUX.lire(cle);
        if (total == null) {
            try (PreparedStatement ps = preparer(c, sql, params); ResultSet rs = ps.executeQuery()) {
                rs.next();
                total = rs.getInt(1);
            }
            Caches.TOTAUX.mettre(cle, total);
        }
        return total;
    }

    private List<ProduitTrouve> listerProduits(Connection c, CritereRecherche critere) throws SQLException {
        List<Object> params = new ArrayList<>();
        boolean avecTexte = !critere.getTexte().isEmpty();

        StringBuilder sql = new StringBuilder("SELECT p.id, p.nom, p.marque, MIN(o.prix) AS prix_min,"
                + " COUNT(*) AS nb_offres, SUM(o.stock_physique - o.stock_reserve) AS dispo,"
                + " MAX(p.date_creation) AS date_creation");
        if (avecTexte) {
            sql.append(", MAX(").append(MATCH).append(") AS score");
            params.add(texteBooleen(critere.getTexte()));
        }
        sql.append(FROM).append(where(critere, null, params));
        sql.append(" GROUP BY p.id, p.nom, p.marque");

        String tri = critere.getTri();
        if (CritereRecherche.TRI_PRIX_CROISSANT.equals(tri)) {
            sql.append(" ORDER BY prix_min ASC, p.id");
        } else if (CritereRecherche.TRI_PRIX_DECROISSANT.equals(tri)) {
            sql.append(" ORDER BY prix_min DESC, p.id");
        } else if (CritereRecherche.TRI_NOUVEAUTE.equals(tri) || !avecTexte) {
            sql.append(" ORDER BY date_creation DESC, p.id DESC");
        } else {
            sql.append(" ORDER BY score DESC, p.id");
        }
        sql.append(" LIMIT ? OFFSET ?");
        params.add(critere.getTaillePage());
        params.add((critere.getPage() - 1) * critere.getTaillePage());

        List<ProduitTrouve> produits = new ArrayList<>();
        try (PreparedStatement ps = preparer(c, sql.toString(), params); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProduitTrouve pt = new ProduitTrouve();
                pt.setProduitId(rs.getLong("id"));
                pt.setNom(rs.getString("nom"));
                pt.setMarque(rs.getString("marque"));
                pt.setPrixMin(rs.getBigDecimal("prix_min"));
                pt.setNombreOffres(rs.getInt("nb_offres"));
                pt.setStockDisponible(rs.getInt("dispo"));
                produits.add(pt);
            }
        }
        return produits;
    }

    // ---------- Facettes (EF-11) ----------

    private List<ValeurFacette> facetteCategories(Connection c, CritereRecherche critere) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT cat.id, cat.nom, COUNT(*) FROM produit p"
                + " JOIN categorie cat ON cat.id = p.categorie_id"
                + whereExiste(critere, FACETTE_CATEGORIE, params)
                + " GROUP BY cat.id, cat.nom ORDER BY 3 DESC, cat.nom";
        return lireFacette(c, sql, params);
    }

    private List<ValeurFacette> facetteMarques(Connection c, CritereRecherche critere) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT p.marque, p.marque, COUNT(*) FROM produit p"
                + whereExiste(critere, FACETTE_MARQUE, params) + " AND p.marque IS NOT NULL"
                + " GROUP BY p.marque ORDER BY 3 DESC, p.marque";
        return lireFacette(c, sql, params);
    }

    private List<ValeurFacette> facetteVendeurs(Connection c, CritereRecherche critere) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT b.id, b.nom, COUNT(DISTINCT p.id)" + FROM
                + where(critere, FACETTE_VENDEUR, params)
                + " GROUP BY b.id, b.nom ORDER BY 3 DESC, b.nom";
        return lireFacette(c, sql, params);
    }

    /** Couleur, Taille, Stockage... : les noms viennent de la table attribut_produit. */
    private void facettesAttributs(Connection c, CritereRecherche critere, Map<String, List<ValeurFacette>> facettes)
            throws SQLException {
        // 1) Tous les attributs, avec tous les filtres appliqués
        List<Object> params = new ArrayList<>();
        String sql = "SELECT a.nom, a.valeur, COUNT(*) FROM attribut_produit a"
                + " JOIN produit p ON p.id = a.produit_id"
                + whereExiste(critere, null, params)
                + " GROUP BY a.nom, a.valeur ORDER BY a.nom, 3 DESC, a.valeur";
        // lireFacette range (nom, valeur, nombre) dans (code, libellé, nombre)
        for (ValeurFacette v : lireFacette(c, sql, params)) {
            String nom = v.getCode();
            if (!facettes.containsKey(nom)) {
                facettes.put(nom, new ArrayList<>());
            }
            facettes.get(nom).add(new ValeurFacette(v.getLibelle(), v.getLibelle(), v.getNombre()));
        }
        // 2) Pour un attribut déjà coché, on recompte sans son propre filtre
        for (String nom : critere.getAttributs().keySet()) {
            List<Object> p2 = new ArrayList<>();
            String sql2 = "SELECT a.valeur, a.valeur, COUNT(*) FROM attribut_produit a"
                    + " JOIN produit p ON p.id = a.produit_id"
                    + whereExiste(critere, nom, p2) + " AND a.nom = ?"
                    + " GROUP BY a.valeur ORDER BY 3 DESC, a.valeur";
            p2.add(nom);
            facettes.put(nom, lireFacette(c, sql2, p2));
        }
    }

    // Cache des comptages de facettes (J4) : la clé est la requête SQL + ses paramètres
    private List<ValeurFacette> lireFacette(Connection c, String sql, List<Object> params) throws SQLException {
        String cle = sql + params;
        List<ValeurFacette> valeurs = Caches.FACETTES.lire(cle);
        if (valeurs != null) {
            return valeurs;
        }
        valeurs = new ArrayList<>();
        try (PreparedStatement ps = preparer(c, sql, params); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                valeurs.add(new ValeurFacette(rs.getString(1), rs.getString(2), rs.getInt(3)));
            }
        }
        Caches.FACETTES.mettre(cle, valeurs);
        return valeurs;
    }

    // ---------- Construction du WHERE ----------

    /**
     * Forme jointure : « WHERE ... » avec les conditions sur le produit puis sur l'offre.
     * @param exclure nom d'une facette dont on ignore le filtre (null = tous les filtres)
     */
    private String where(CritereRecherche critere, String exclure, List<Object> params) {
        return " WHERE 1 = 1" + conditionsProduit(critere, exclure, params) + conditionsOffre(critere, exclure, params);
    }

    /** Forme EXISTS : conditions sur le produit, puis « il existe une offre valable qui respecte les filtres ». */
    private String whereExiste(CritereRecherche critere, String exclure, List<Object> params) {
        return " WHERE 1 = 1" + conditionsProduit(critere, exclure, params)
                + EXISTE_OFFRE + conditionsOffre(critere, exclure, params) + ")";
    }

    private String conditionsProduit(CritereRecherche critere, String exclure, List<Object> params) {
        StringBuilder w = new StringBuilder();
        if (!critere.getTexte().isEmpty()) {
            w.append(" AND ").append(MATCH);
            params.add(texteBooleen(critere.getTexte()));
        }
        if (!FACETTE_CATEGORIE.equals(exclure) && !critere.getCategories().isEmpty()) {
            w.append(" AND p.categorie_id IN (").append(marques(critere.getCategories().size())).append(")");
            params.addAll(critere.getCategories());
        }
        if (!FACETTE_MARQUE.equals(exclure) && !critere.getMarques().isEmpty()) {
            w.append(" AND p.marque IN (").append(marques(critere.getMarques().size())).append(")");
            params.addAll(critere.getMarques());
        }
        for (Map.Entry<String, List<String>> attribut : critere.getAttributs().entrySet()) {
            if (attribut.getKey().equals(exclure) || attribut.getValue().isEmpty()) {
                continue;
            }
            w.append(" AND p.id IN (SELECT produit_id FROM attribut_produit WHERE nom = ? AND valeur IN (")
                    .append(marques(attribut.getValue().size())).append("))");
            params.add(attribut.getKey());
            params.addAll(attribut.getValue());
        }
        if (critere.getNoteMin() != null) {
            // Sous-requête NON corrélée, dans une table dérivée « notes » : MySQL la calcule UNE fois
            // (avant : la moyenne était recalculée pour chaque produit)
            w.append(" AND p.id IN (SELECT produit_id FROM (SELECT o2.produit_id FROM avis av"
                    + " JOIN ligne_commande lc ON lc.id = av.ligne_commande_id"
                    + " JOIN offre o2 ON o2.id = lc.offre_id"
                    + " GROUP BY o2.produit_id HAVING AVG(av.note) >= ?) notes)");
            params.add(critere.getNoteMin());
        }
        return w.toString();
    }

    private String conditionsOffre(CritereRecherche critere, String exclure, List<Object> params) {
        StringBuilder w = new StringBuilder();
        if (!FACETTE_VENDEUR.equals(exclure) && !critere.getBoutiques().isEmpty()) {
            w.append(" AND o.boutique_id IN (").append(marques(critere.getBoutiques().size())).append(")");
            params.addAll(critere.getBoutiques());
        }
        if (critere.getPrixMin() != null) {
            w.append(" AND o.prix >= ?");
            params.add(critere.getPrixMin());
        }
        if (critere.getPrixMax() != null) {
            w.append(" AND o.prix <= ?");
            params.add(critere.getPrixMax());
        }
        if (critere.isDisponibleSeulement()) {
            w.append(" AND o.stock_physique - o.stock_reserve > 0");
        }
        return w.toString();
    }

    /** « ?, ?, ? » pour une liste IN de n éléments. */
    private String marques(int n) {
        StringBuilder s = new StringBuilder("?");
        for (int i = 1; i < n; i++) {
            s.append(", ?");
        }
        return s.toString();
    }

    /** « tele samsung » devient « +tele* +samsung* » : tous les mots, début de mot accepté. */
    private String texteBooleen(String texte) {
        StringBuilder s = new StringBuilder();
        for (String mot : texte.split("\\s+")) {
            String propre = mot.replaceAll("[^\\p{L}\\p{N}]", "");
            if (!propre.isEmpty()) {
                s.append("+").append(propre).append("* ");
            }
        }
        return s.toString().trim();
    }

    private PreparedStatement preparer(Connection c, String sql, List<Object> params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
        return ps;
    }
}
