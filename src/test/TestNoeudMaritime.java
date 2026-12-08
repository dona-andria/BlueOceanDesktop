package test;

import algorithme.graphe.NoeudMaritime;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class TestNoeudMaritime {

    @Test
    @DisplayName("T21 - Distance Haversine entre Toamasina et Mahajanga")
    void testDistanceHaversine() {
        NoeudMaritime toamasina = new NoeudMaritime(
            1, "Toamasina", -18.1477, 49.4022, false);
        NoeudMaritime mahajanga = new NoeudMaritime(
            2, "Mahajanga", -15.7166, 46.3167, false);

        double dist = toamasina.distanceVers(mahajanga);

        // Distance réelle ≈ 430 km (tolérance 50 km)
        assertTrue(dist > 380 && dist < 480,
            "Distance Toamasina-Mahajanga doit etre ~430 km, obtenu : "
            + dist);
    }

    @Test
    @DisplayName("T22 - Distance d'un noeud à lui-même = 0")
    void testDistanceVersLuiMeme() {
        NoeudMaritime n = new NoeudMaritime(
            1, "Test", -18.0, 47.0, false);
        assertEquals(0.0, n.distanceVers(n), 0.0001,
            "Distance vers soi-meme doit etre 0");
    }

    @Test
    @DisplayName("T23 - Statut danger modifiable")
    void testStatutDanger() {
        NoeudMaritime n = new NoeudMaritime(
            1, "Zone", -18.0, 47.0, false);
        assertFalse(n.isZoneDangereuse());
        n.setZoneDangereuse(true);
        assertTrue(n.isZoneDangereuse());
    }
}