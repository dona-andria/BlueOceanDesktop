package algorithme.structures;

import java.util.*;

/**
 * Table de hachage pour le cache des dernières positions GPS.
 * Implémentation manuelle avec gestion des collisions par chaînage.
 *
 * Justification :
 *   - Accès en O(1) amorti pour get/put
 *   - Adapté au contexte temps réel : mise à jour fréquente des positions
 *   - Chaînage (LinkedList sur collision) évite les collisions catastrophiques
 *
 * Complexité :
 *   get()  : O(1) amorti, O(n) pire cas (collisions)
 *   put()  : O(1) amorti
 *   Mémoire: O(n) — n = nombre de bateaux
 */
public class TableHachageGPS {

    private static final int CAPACITE_INITIALE = 16;
    private static final double FACTEUR_CHARGE  = 0.75;

    private List<EntreeGPS>[] table;
    private int taille;
    private int capacite;

    @SuppressWarnings("unchecked")
    public TableHachageGPS() {
        this.capacite = CAPACITE_INITIALE;
        this.table    = new LinkedList[capacite];
        this.taille   = 0;
    }

    /**
     * Fonction de hachage : idBateau → index tableau
     * Utilise la méthode de multiplication (Knuth)
     */
    private int hacher(int idBateau) {
        long h = (long)(idBateau * 2654435769L);
        return (int)(h % capacite + capacite) % capacite;
    }

    /**
     * Enregistre la dernière position d'un bateau.
     * O(1) amorti
     */
    public void mettreAJour(int idBateau, double latitude,
                            double longitude, long timestamp) {
        if ((double) taille / capacite >= FACTEUR_CHARGE) {
            rehacher();
        }
        int index = hacher(idBateau);
        if (table[index] == null) {
            table[index] = new LinkedList<>();
        }
        // Chercher si entrée existante (mise à jour)
        for (EntreeGPS e : table[index]) {
            if (e.idBateau == idBateau) {
                e.latitude  = latitude;
                e.longitude = longitude;
                e.timestamp = timestamp;
                return;
            }
        }
        // Nouvelle entrée
        table[index].add(new EntreeGPS(idBateau, latitude,
            longitude, timestamp));
        taille++;
    }

    /**
     * Récupère la dernière position d'un bateau.
     * O(1) amorti
     */
    public EntreeGPS getPosition(int idBateau) {
        int index = hacher(idBateau);
        if (table[index] == null) return null;
        for (EntreeGPS e : table[index]) {
            if (e.idBateau == idBateau) return e;
        }
        return null;
    }

    /**
     * Redimensionne la table quand facteur de charge dépasse 0.75.
     * O(n)
     */
    @SuppressWarnings("unchecked")
    private void rehacher() {
        capacite *= 2;
        List<EntreeGPS>[] nouvelleTable = new LinkedList[capacite];
        for (List<EntreeGPS> bucket : table) {
            if (bucket != null) {
                for (EntreeGPS e : bucket) {
                    int index = hacher(e.idBateau);
                    if (nouvelleTable[index] == null) {
                        nouvelleTable[index] = new LinkedList<>();
                    }
                    nouvelleTable[index].add(e);
                }
            }
        }
        table = nouvelleTable;
        System.out.println("[TableHachageGPS] Rehachage → capacite : "
            + capacite);
    }

    public int getTaille()   { return taille; }
    public int getCapacite() { return capacite; }

    // ── Entrée GPS ────────────────────────────────────────────────────
    public static class EntreeGPS {
        public int    idBateau;
        public double latitude;
        public double longitude;
        public long   timestamp;

        public EntreeGPS(int idBateau, double latitude,
                         double longitude, long timestamp) {
            this.idBateau  = idBateau;
            this.latitude  = latitude;
            this.longitude = longitude;
            this.timestamp = timestamp;
        }

        @Override
        public String toString() {
            return String.format("Bateau#%d [%.4f, %.4f] @%d",
                idBateau, latitude, longitude, timestamp);
        }
    }
}