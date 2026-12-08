package algorithme.graphe;

import algorithme.structures.MinHeap;
import java.util.*;

/**
 * Algorithme de Dijkstra pour trouver le chemin maritime le plus sûr.
 *
 * PROBLÈME FORMALISÉ :
 *   Entrée  : graphe G=(V,E), noeud source s, noeud destination d
 *   Sortie  : chemin P = [s, v1, v2, ..., d] minimisant la somme des poids
 *   Poids   : distance Haversine (km) + pénalité 1000 si zone dangereuse
 *
 * ALGORITHME :
 *   1. dist[s] = 0, dist[v] = ∞ pour tout v ≠ s
 *   2. Insérer tous les noeuds dans le MinHeap
 *   3. Tant que heap non vide :
 *      a. Extraire u = noeud de distance minimale
 *      b. Pour chaque voisin v de u :
 *         si dist[u] + poids(u,v) < dist[v] alors
 *            dist[v] = dist[u] + poids(u,v)
 *            predecesseur[v] = u
 *            insérer (v, dist[v]) dans heap
 *   4. Reconstruire chemin depuis predecesseur[]
 *
 * COMPLEXITÉ :
 *   Temps   : O((V + E) log V) avec MinHeap binaire
 *   Mémoire : O(V + E) pour graphe + O(V) pour dist[] et pred[]
 *
 * BASELINE (pour comparaison) :
 *   Recherche exhaustive BFS : O(V * E) — implémentée dans baselineBFS()
 */
public class Dijkstra {

    private GrapheMaritime graphe;

    // Résultats après exécution
    private double[] distances;    // distances minimales depuis source
    private int[]    predecesseurs; // noeud précédent sur le chemin optimal
    private boolean  execute;

    public Dijkstra(GrapheMaritime graphe) {
        this.graphe  = graphe;
        this.execute = false;
    }

    /**
     * Exécute Dijkstra depuis le noeud source.
     * Complexité : O((V + E) log V)
     */
    public void executer(int idSource) {
        int n = graphe.getNombreNoeuds();
        // Mapper les IDs de noeuds vers indices 0..n-1
        List<NoeudMaritime> noeuds =
            new ArrayList<>(graphe.getTousLesNoeuds());
        Map<Integer, Integer> idVersIndex = new HashMap<>();
        for (int i = 0; i < noeuds.size(); i++) {
            idVersIndex.put(noeuds.get(i).getId(), i);
        }

        distances    = new double[n];
        predecesseurs = new int[n];
        Arrays.fill(distances,     Double.MAX_VALUE);
        Arrays.fill(predecesseurs, -1);

        int sourceIndex = idVersIndex.get(idSource);
        distances[sourceIndex] = 0.0;

        // MinHeap avec capacité = n * nombre d'aretes max (lazy deletion)
        MinHeap heap = new MinHeap(n * 10);
        heap.insert(idSource, 0.0);

        boolean[] visite = new boolean[n];

        long debut = System.nanoTime(); // mesure performance

        while (!heap.isEmpty()) {
            int idCourant = heap.peekId();
            double distCourante = heap.peekDist();
            heap.extractMin();

            int indexCourant = idVersIndex.get(idCourant);
            if (visite[indexCourant]) continue;
            visite[indexCourant] = true;

            // Relaxation des arêtes
            for (AreteMaritime arete : graphe.getVoisins(idCourant)) {
                int idVoisin    = arete.getDestination().getId();
                int indexVoisin = idVersIndex.get(idVoisin);

                if (!visite[indexVoisin]) {
                    double nouvelleDistance =
                        distances[indexCourant] + arete.getPoids();

                    if (nouvelleDistance < distances[indexVoisin]) {
                        distances[indexVoisin]    = nouvelleDistance;
                        predecesseurs[indexVoisin] = idCourant;
                        heap.insert(idVoisin, nouvelleDistance);
                    }
                }
            }
        }

        long fin = System.nanoTime();
        this.tempsExecutionNs = fin - debut;
        this.noeudsIndex      = idVersIndex;
        this.execute          = true;

        System.out.println("[Dijkstra] Execution : "
            + (tempsExecutionNs / 1_000_000.0) + " ms");
    }

    private long tempsExecutionNs;
    private Map<Integer, Integer> noeudsIndex;

    /**
     * Reconstruit le chemin optimal de source vers destination.
     * Complexité : O(V)
     */
    public ResultatChemin getChemin(int idSource, int idDest) {
        if (!execute) {
            throw new IllegalStateException(
                "executer() doit etre appele avant getChemin()");
        }

        int indexDest = noeudsIndex.get(idDest);
        if (distances[indexDest] == Double.MAX_VALUE) {
            return new ResultatChemin(null, Double.MAX_VALUE,
                "Aucun chemin accessible (zones trop dangereuses ?)");
        }

        // Reconstruire le chemin par remontée des predecesseurs
        List<Integer> chemin = new ArrayList<>();
        int courant = idDest;
        while (courant != -1) {
            chemin.add(0, courant);
            if (courant == idSource) break;
            courant = predecesseurs[noeudsIndex.get(courant)];
        }

        double distanceTotale = distances[indexDest];
        // Soustraire pénalités pour afficher distance réelle
        double distanceReelle = distanceTotale % 1000;

        return new ResultatChemin(chemin, distanceTotale,
            String.format("Chemin optimal : %.1f km (poids avec securite)",
                distanceTotale));
    }

    /**
     * BASELINE : Recherche BFS exhaustive (solution naïve).
     * Complexité : O(V * E) — beaucoup plus lent que Dijkstra.
     * Sert à comparer les performances.
     */
    public ResultatChemin baselineBFS(int idSource, int idDest) {
        long debut = System.nanoTime();

        // BFS : trouve un chemin mais pas nécessairement le plus court
        Map<Integer, Integer> predecesseurBFS = new HashMap<>();
        Queue<Integer> file = new LinkedList<>();
        Set<Integer>   visites = new HashSet<>();

        file.add(idSource);
        visites.add(idSource);
        predecesseurBFS.put(idSource, -1);

        while (!file.isEmpty()) {
            int courant = file.poll();
            if (courant == idDest) break;

            for (AreteMaritime a : graphe.getVoisins(courant)) {
                int voisin = a.getDestination().getId();
                if (!visites.contains(voisin)) {
                    visites.add(voisin);
                    predecesseurBFS.put(voisin, courant);
                    file.add(voisin);
                }
            }
        }

        long fin = System.nanoTime();
        long tempsNs = fin - debut;
        System.out.println("[BFS Baseline] Execution : "
            + (tempsNs / 1_000_000.0) + " ms");

        if (!predecesseurBFS.containsKey(idDest)) {
            return new ResultatChemin(null, -1, "Aucun chemin BFS");
        }

        List<Integer> chemin = new ArrayList<>();
        int courant = idDest;
        while (courant != -1) {
            chemin.add(0, courant);
            courant = predecesseurBFS.getOrDefault(courant, -1);
        }

        // Calcul du poids réel du chemin BFS
        double poidsBFS = 0;
        for (int i = 0; i < chemin.size() - 1; i++) {
            for (AreteMaritime a : graphe.getVoisins(chemin.get(i))) {
                if (a.getDestination().getId() == chemin.get(i + 1)) {
                    poidsBFS += a.getPoids();
                    break;
                }
            }
        }

        return new ResultatChemin(chemin, poidsBFS,
            String.format("[BFS] Chemin en %.1f km "
                + "(non optimise, %d ms)",
                poidsBFS, tempsNs / 1_000_000));
    }

    public long getTempsExecutionNs() { return tempsExecutionNs; }

    // ── Classe résultat imbriquée ──────────────────────────────────────
    public static class ResultatChemin {
        public final List<Integer> chemin;
        public final double        poidsTotalKm;
        public final String        description;

        public ResultatChemin(List<Integer> chemin,
                              double poidsTotalKm, String description) {
            this.chemin       = chemin;
            this.poidsTotalKm = poidsTotalKm;
            this.description  = description;
        }

        @Override
        public String toString() {
            if (chemin == null) return "Aucun chemin : " + description;
            return description + " | Noeuds : " + chemin;
        }
    }
}