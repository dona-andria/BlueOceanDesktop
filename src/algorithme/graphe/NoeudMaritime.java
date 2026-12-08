package algorithme.graphe;

/**
 * Représente un point géographique maritime (port, zone de pêche, point de passage).
 * Structure : utilisée comme sommet dans le graphe maritime.
 */
public class NoeudMaritime {

    private int id;
    private String nom;
    private double latitude;
    private double longitude;
    private boolean zoneDangereuse; // true si signalement actif ou alerte météo

    public NoeudMaritime(int id, String nom, double latitude,
                         double longitude, boolean zoneDangereuse) {
        this.id = id;
        this.nom = nom;
        this.latitude = latitude;
        this.longitude = longitude;
        this.zoneDangereuse = zoneDangereuse;
    }

    /**
     * Calcule la distance réelle en km entre deux noeuds
     * via la formule de Haversine (distance sur sphère).
     * Complexité : O(1)
     */
    public double distanceVers(NoeudMaritime autre) {
        final double R = 6371.0; // rayon Terre en km
        double dLat = Math.toRadians(autre.latitude - this.latitude);
        double dLon = Math.toRadians(autre.longitude - this.longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(this.latitude))
                 * Math.cos(Math.toRadians(autre.latitude))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isZoneDangereuse() { return zoneDangereuse; }
    public void setZoneDangereuse(boolean v) { this.zoneDangereuse = v; }

    @Override
    public String toString() {
        return "Noeud[" + id + "|" + nom + "|"
             + (zoneDangereuse ? "DANGER" : "OK") + "]";
    }
}