package algorithme.graphe;

/**
 * Représente une route maritime entre deux noeuds.
 * Le poids = distance en km + pénalité si zone dangereuse.
 */
public class AreteMaritime {

    private NoeudMaritime source;
    private NoeudMaritime destination;
    private double poids; // distance réelle en km

    // Pénalité appliquée si la destination est une zone dangereuse
    public static final double PENALITE_DANGER = 1000.0;

    public AreteMaritime(NoeudMaritime source, NoeudMaritime destination) {
        this.source      = source;
        this.destination = destination;
        // Poids = distance Haversine + pénalité si zone dangereuse
        this.poids = source.distanceVers(destination)
                   + (destination.isZoneDangereuse() ? PENALITE_DANGER : 0.0);
    }

    public NoeudMaritime getSource()      { return source; }
    public NoeudMaritime getDestination() { return destination; }
    public double getPoids()              { return poids; }

    // Recalcule le poids si le statut danger change
    public void recalculerPoids() {
        this.poids = source.distanceVers(destination)
                   + (destination.isZoneDangereuse() ? PENALITE_DANGER : 0.0);
    }
}