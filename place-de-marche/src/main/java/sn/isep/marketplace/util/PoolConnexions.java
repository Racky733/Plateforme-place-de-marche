package sn.isep.marketplace.util;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/*
 * Pool de connexions écrit à la main (J4).
 * Ouvrir une connexion MySQL coûte cher (réseau + authentification) : on en garde
 * quelques-unes ouvertes dans une file et on les prête aux services.
 * Quand un service fait close(), la connexion n'est pas fermée : elle retourne dans la file.
 */
public class PoolConnexions {

    private final String url;
    private final String utilisateur;
    private final String motDePasse;
    private final int taille;
    private final long attenteMaxMs;
    private final BlockingQueue<Connection> libres;
    private int creees = 0;                    // protégé par synchronized

    public PoolConnexions(String url, String utilisateur, String motDePasse, int taille, long attenteMaxMs) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
        this.taille = taille;
        this.attenteMaxMs = attenteMaxMs;
        this.libres = new ArrayBlockingQueue<>(taille);
    }

    // Prête une connexion : une libre, sinon une nouvelle (si on n'a pas atteint la taille), sinon on attend
    public Connection emprunter() throws SQLException {
        Connection vraie = libres.poll();
        if (vraie == null) {
            vraie = creerSiPossible();
        }
        if (vraie == null) {
            try {
                vraie = libres.poll(attenteMaxMs, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new SQLException("Attente d'une connexion interrompue", e);
            }
            if (vraie == null) {
                throw new SQLException("Pool saturé : aucune connexion libre après " + attenteMaxMs + " ms");
            }
        }
        if (!vraie.isValid(2)) {               // MySQL a pu couper une connexion restée longtemps inutilisée
            fermerSansErreur(vraie);
            vraie = DriverManager.getConnection(url, utilisateur, motDePasse);
        }
        return envelopper(vraie);
    }

    private synchronized Connection creerSiPossible() throws SQLException {
        if (creees >= taille) {
            return null;
        }
        Connection c = DriverManager.getConnection(url, utilisateur, motDePasse);
        creees++;
        return c;
    }

    // Remet la connexion propre (comme neuve) dans la file
    private void rendre(Connection vraie) {
        try {
            if (!vraie.getAutoCommit()) {
                vraie.rollback();              // une transaction oubliée ne doit pas passer au service suivant
                vraie.setAutoCommit(true);
            }
            libres.offer(vraie);
        } catch (SQLException e) {
            fermerSansErreur(vraie);
            synchronized (this) {
                creees--;
            }
        }
    }

    // Nombre de connexions réellement ouvertes vers MySQL
    public synchronized int getCreees() {
        return creees;
    }

    public void fermerTout() {
        Connection c;
        while ((c = libres.poll()) != null) {
            fermerSansErreur(c);
        }
    }

    private static void fermerSansErreur(Connection c) {
        try {
            c.close();
        } catch (SQLException ignoree) {
            // déjà fermée
        }
    }

    // Le service reçoit une « fausse » Connection : toutes les méthodes vont à la vraie,
    // sauf close() qui rend la connexion au pool au lieu de la fermer.
    private Connection envelopper(Connection vraie) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                new ConnexionPretee(vraie));
    }

    private class ConnexionPretee implements InvocationHandler {
        private final Connection vraie;
        private boolean rendue = false;

        ConnexionPretee(Connection vraie) {
            this.vraie = vraie;
        }

        @Override
        public Object invoke(Object proxy, Method methode, Object[] args) throws Throwable {
            String nom = methode.getName();
            if (nom.equals("close")) {
                if (!rendue) {
                    rendue = true;
                    rendre(vraie);
                }
                return null;
            }
            if (nom.equals("isClosed")) {
                return rendue || vraie.isClosed();
            }
            if (rendue) {
                throw new SQLException("Connexion déjà rendue au pool");
            }
            try {
                return methode.invoke(vraie, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();            // on renvoie la vraie SQLException, pas l'enveloppe
            }
        }
    }
}
