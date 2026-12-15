package sn.isep.marketplace.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mysql.cj.util.Util;

import sn.isep.marketplace.modele.Adresse;
import sn.isep.marketplace.modele.Commande;
import sn.isep.marketplace.modele.LignePanier;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Panier;
import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.util.ConnexionBD;
import sn.isep.marketplace.dao.*;

public class PanierService {
        private final Offre offre = new Offre();
        private final OffreDao offreDao = new JdbcOffreDao();
        private final BoutiqueDao boutiqueDao = new JdbcBoutiqueDao();
        private final ConnexionBD bd;
        private final LignePanierDao lignePanierDao = new jdbcLignePanierDao();
        private final PanierDao panierDao = new jdbcPanierDao();
            public PanierService(ConnexionBD bd){
        this.bd = bd;
    }
        public LignePanier ajouterLignePanier(Utilisateur client, Offre offre){
            try (Connection c = bd.ouvrir()){
                if(offreDao.trouverParId(c, offre.getId()).isPresent()) {
                    throw new OperationInterditeException("l'offre est deja présente dans le panier");
                }
                LignePanier lp = new LignePanier();
                lignePanierDao.inserer(c, lp);
                return lp;
            }
            catch(SQLException e){
                throw new RuntimeException("Erreur de connection à la base");
            }
        }
        public LignePanier modifierLignePanier(Utilisateur client, LignePanier lp){
            int quantitemod = 0;
            // l'utilisateur va entrer la quantité, j'initialize à zero pour que le code compile
            try (Connection c = bd.ouvrir()){
                
                if(quantitemod > offre.getStockDisponible()){
                    throw new OperationInterditeException("La quantité est superieur au stock disponible");
                }
                lignePanierDao.modifierQuantite(c, lp.getId(), quantitemod);
                return lp;
            }
                        catch(SQLException e){
                throw new RuntimeException("Erreur de connection à la base");
            }
        }
        public String retirerLignePanier(Utilisateur client, LignePanier lp){
            try (Connection c = bd.ouvrir()){
                Optional<LignePanier> trouve = lignePanierDao.trouverParId(c, lp.getId());
                if(trouve.isEmpty()){
                    throw new OperationInterditeException("cette Ligne est introuvable");
                }
                lignePanierDao.supprimer(c, lp.getId());
                return "Ligne Supprimée";
            }
            catch(SQLException e){
                throw new RuntimeException("Erreur de connection à la base");
            }
        }
        public Panier viderPanier(Utilisateur client, Panier p){
            try (Connection c = bd.ouvrir()){
                for (LignePanier Lignes : p.getLignes()) {
                    if(p.getLignes().isEmpty() == false){
                        retirerLignePanier(client, Lignes);
                    }
                }
                
        }
        catch(SQLException e){
                throw new RuntimeException("Erreur de connection à la base");
            }
            return p;
    }
        public Commande validerPanier(Utilisateur client, Panier p){
            try (Connection c = bd.ouvrir()){
                if(p.getLignes().isEmpty()){
                    throw new OperationInterditeException("impossible de créer une commande sur un panier vide");
                }
                Commande co = new Commande();
                viderPanier(client, p);
                return co;
            }
            catch(SQLException e){
                throw new RuntimeException("Erreur de connection à la base");
            }
        }
        }


