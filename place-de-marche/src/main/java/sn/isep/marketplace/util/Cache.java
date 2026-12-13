package sn.isep.marketplace.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/*
 * Petit cache en mémoire (J4) : garde le résultat d'une requête pendant une durée de vie (TTL).
 * ConcurrentHashMap : plusieurs threads peuvent lire et écrire en même temps sans se gêner.
 * V = le type de ce qu'on range (Produit, List<Categorie>, ResultatRecherche...).
 */
public class Cache<V> {

    private static class Entree<V> {
        final V valeur;
        final long expireA;               // en millisecondes (System.currentTimeMillis)

        Entree(V valeur, long expireA) {
            this.valeur = valeur;
            this.expireA = expireA;
        }
    }

    // false = tous les caches sont coupés (pour mesurer « avant optimisation » avec l'injecteur)
    public static volatile boolean actif = true;

    private final String nom;
    private final long dureeDeVieMs;
    private final int tailleMax;
    private final ConcurrentHashMap<String, Entree<V>> entrees = new ConcurrentHashMap<>();
    private final AtomicLong trouves = new AtomicLong();
    private final AtomicLong rates = new AtomicLong();

    public Cache(String nom, long dureeDeVieMs, int tailleMax) {
        this.nom = nom;
        this.dureeDeVieMs = dureeDeVieMs;
        this.tailleMax = tailleMax;
    }

    // Renvoie la valeur, ou null si elle n'est pas là ou si elle est périmée
    public V lire(String cle) {
        if (!actif) {
            return null;
        }
        Entree<V> e = entrees.get(cle);
        if (e == null || e.expireA < System.currentTimeMillis()) {
            if (e != null) {
                entrees.remove(cle);
            }
            rates.incrementAndGet();
            return null;
        }
        trouves.incrementAndGet();
        return e.valeur;
    }

    public void mettre(String cle, V valeur) {
        if (!actif) {
            return;
        }
        if (entrees.size() >= tailleMax) {
            retirerPerimees();
            if (entrees.size() >= tailleMax) {
                entrees.clear();          // toujours plein : on repart de zéro (stratégie simple)
            }
        }
        entrees.put(cle, new Entree<>(valeur, System.currentTimeMillis() + dureeDeVieMs));
    }

    private void retirerPerimees() {
        long maintenant = System.currentTimeMillis();
        for (String cle : entrees.keySet()) {
            Entree<V> e = entrees.get(cle);
            if (e != null && e.expireA < maintenant) {
                entrees.remove(cle);
            }
        }
    }

    // Invalidation : à appeler quand la donnée change en base
    public void invalider(String cle) {
        entrees.remove(cle);
    }

    public void vider() {
        entrees.clear();
    }

    // Pour le rapport : « 92 % de réponses servies par le cache »
    public String statistiques() {
        long t = trouves.get();
        long r = rates.get();
        long total = t + r;
        long pourcent = total == 0 ? 0 : 100 * t / total;
        return nom + " : " + t + " trouvés / " + total + " lectures (" + pourcent + " %), " + entrees.size() + " entrées";
    }
}
