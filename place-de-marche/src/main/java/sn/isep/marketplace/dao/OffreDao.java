package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.EtatOffre;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.Produit;

public interface OffreDao {
    
    void inserer(Connection c, Offre o) throws SQLException;

    Optional<Offre> trouverParId(Connection c, long id) throws SQLException;

    Optional<Offre> trouverParBoutiqueProduitEtat(Connection c, Boutique b, Produit p, EtatOffre etat) throws SQLException;

    List<Offre> listerActivesParProduit(Connection c, Produit p) throws SQLException;

    List<Offre> listerParBoutique(Connection c, Boutique b) throws SQLException;

    void modifier(Connection c, Offre o) throws SQLException;

    void desactiverToutesLesOffres(Connection c, Boutique b) throws SQLException;

    boolean modifierStock(Connection c, Offre o) throws SQLException;
}
