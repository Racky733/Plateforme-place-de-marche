package sn.isep.marketplace.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnexionBD {
    private final String url;
    private final String utilisateur;
    private final String motDePasse;
    private final PoolConnexions pool;         // null = sans pool (une connexion neuve à chaque fois)

    public ConnexionBD(String url, String utilisateur, String motDePasse) {
        this(url, utilisateur, motDePasse, 0);
    }

    public ConnexionBD(String url, String utilisateur, String motDePasse, int taillePool) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
        if (taillePool > 0) {
            this.pool = new PoolConnexions(url, utilisateur, motDePasse, taillePool, 5000);
        } else {
            this.pool = null;
        }
    }

    public static ConnexionBD depuisFichier(String ressource) throws IOException {
        try (InputStream in = ConnexionBD.class.getClassLoader().getResourceAsStream(ressource)) {
            if (in == null) {
                throw new IOException("Fichier introuvable : " + ressource);
            }
            Properties p = new Properties();
            p.load(in);
            // bd.pool.taille absent => 10 connexions ; 0 => pas de pool (pour comparer avant/après)
            int taillePool = Integer.parseInt(p.getProperty("bd.pool.taille", "10").trim());
            return new ConnexionBD(
                p.getProperty("bd.url"),
                p.getProperty("bd.username"),
                p.getProperty("bd.password"),
                taillePool);
        }
    }

    public Connection ouvrir() throws SQLException {
        if (pool != null) {
            return pool.emprunter();
        }
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    public PoolConnexions getPool() {
        return pool;
    }
}
