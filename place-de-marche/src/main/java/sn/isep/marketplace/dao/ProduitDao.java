package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.Produit;

public interface ProduitDao {
    void inserer(Connection c, Produit p) throws SQLException;
    Optional<Produit> trouverParId(Connection c, long id) throws SQLException;
    List<Produit> listerParCategorie(Connection c, Categorie categorie) throws SQLException;
    List<Produit> rechercherParNom(Connection c, String nom) throws SQLException;
    void modifier(Connection c, Produit p) throws SQLException;
    List<Produit> listerPage(Connection c, int page, int taille) throws SQLException;
    List<Produit> listerApres(Connection c, long dernierId, int taille) throws SQLException;
}
