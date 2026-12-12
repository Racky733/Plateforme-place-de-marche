package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;

import sn.isep.marketplace.modele.CritereRecherche;
import sn.isep.marketplace.modele.ResultatRecherche;

public interface RechercheDao {

    String FACETTE_CATEGORIE = "Catégorie";
    String FACETTE_MARQUE = "Marque";
    String FACETTE_VENDEUR = "Vendeur";

    ResultatRecherche rechercher(Connection c, CritereRecherche critere) throws SQLException;
}
