package algorithme.graphe;

import java.util.*;

/**
 * Graphe orienté représentant le réseau maritime de Madagascar.
 * Structure : liste d'adjacence (HashMap<Integer, List<AreteMaritime>>)
 *
 * Justification du choix :
 * - Liste d'adjacence : O(V+E) en mémoire vs O(V²) pour matrice
 * - Adapté aux graphes creux (réseau maritime = peu d'arêtes par noeud)
 * - Accès en O(1) amorti via HashMap pour trouver voisins d'un noeud
 */
public class GrapheMaritime {

    // Liste d'adjacence : idNoeud → liste des arêtes sortantes
    private Map<Integer, List<AreteMaritime>> adjacence;
    private Map<Integer, NoeudMaritime>       noeuds;

    public GrapheMaritime() {
        this.adjacence = new HashMap<>();
        this.noeuds    = new HashMap<>();
    }

    public void ajouterNoeud(NoeudMaritime n) {
        noeuds.put(n.getId(), n);
        adjacence.putIfAbsent(n.getId(), new ArrayList<>());
    }

    /**
     * Ajoute une arête bidirectionnelle (route maritime dans les deux sens).
     */
    public void ajouterArete(NoeudMaritime source, NoeudMaritime dest) {
        adjacence.get(source.getId()).add(new AreteMaritime(source, dest));
        adjacence.get(dest.getId()).add(new AreteMaritime(dest, source));
    }

    public List<AreteMaritime> getVoisins(int idNoeud) {
        return adjacence.getOrDefault(idNoeud, new ArrayList<>());
    }

    public NoeudMaritime getNoeud(int id) {
        return noeuds.get(id);
    }

    public Collection<NoeudMaritime> getTousLesNoeuds() {
        return noeuds.values();
    }

    public int getNombreNoeuds() { return noeuds.size(); }
    public int getNombreAretes() {
        return adjacence.values().stream()
            .mapToInt(List::size).sum() / 2;
    }

    /**
     * Met à jour le statut danger d'un noeud et recalcule
     * les poids de ses arêtes adjacentes.
     * Appelé quand un signalement ou alerte météo est créé.
     */
    public void mettreAJourDanger(int idNoeud, boolean danger) {
        NoeudMaritime n = noeuds.get(idNoeud);
        if (n != null) {
            n.setZoneDangereuse(danger);
            // Recalcule les arêtes entrantes (chercher dans tous les voisins)
            for (List<AreteMaritime> aretes : adjacence.values()) {
                for (AreteMaritime a : aretes) {
                    if (a.getDestination().getId() == idNoeud) {
                        a.recalculerPoids();
                    }
                }
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("GrapheMaritime [")
          .append(getNombreNoeuds()).append(" noeuds, ")
          .append(getNombreAretes()).append(" aretes]\n");
        for (Map.Entry<Integer, List<AreteMaritime>> e : adjacence.entrySet()) {
            sb.append("  ").append(noeuds.get(e.getKey()).getNom())
              .append(" → ");
            for (AreteMaritime a : e.getValue()) {
                sb.append(a.getDestination().getNom())
                  .append("(").append(String.format("%.1f", a.getPoids()))
                  .append("km) ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}