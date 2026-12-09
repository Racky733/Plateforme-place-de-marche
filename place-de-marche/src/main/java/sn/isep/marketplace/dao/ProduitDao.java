package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.modele.Categorie;

public interface ProduitDao {
    void inserer(Connection c, Produit p) throws SQLException;

    Optional<Produit> trouverParId(Connection c, long id) throws SQLException;

    List<Produit> listerParCategorie(Connection c, Categorie cat) throws SQLException;

    List<Produit> rechercherParNom(Connection c, String nom) throws SQLException;

    void modifier(Connection c, Produit p) throws SQLException;
}
