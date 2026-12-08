package test;

import algorithme.structures.TableHachageGPS;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class TestTableHachageGPS {

    private TableHachageGPS table;

    @BeforeEach
    void setUp() { table = new TableHachageGPS(); }

    @Test
    @DisplayName("T08 - Table vide initialement")
    void testVideInitial() {
        assertEquals(0, table.getTaille());
        assertNull(table.getPosition(999));
    }

    @Test
    @DisplayName("T09 - Insertion et récupération basique")
    void testInsertionRecuperation() {
        table.mettreAJour(1, -18.9137, 47.5361, 1000L);
        TableHachageGPS.EntreeGPS e = table.getPosition(1);

        assertNotNull(e);
        assertEquals(1,       e.idBateau);
        assertEquals(-18.9137, e.latitude,  0.0001);
        assertEquals(47.5361,  e.longitude, 0.0001);
        assertEquals(1000L,    e.timestamp);
    }

    @Test
    @DisplayName("T10 - Mise à jour d'une position existante")
    void testMiseAJour() {
        table.mettreAJour(5, -18.0, 47.0, 1000L);
        table.mettreAJour(5, -19.0, 48.0, 2000L); // mise à jour

        assertEquals(1, table.getTaille()); // toujours 1 entrée
        TableHachageGPS.EntreeGPS e = table.getPosition(5);
        assertEquals(-19.0, e.latitude,  0.0001);
        assertEquals(48.0,  e.longitude, 0.0001);
        assertEquals(2000L, e.timestamp);
    }

    @Test
    @DisplayName("T11 - Plusieurs bateaux sans collision")
    void testPlusieursBateaux() {
        for (int i = 1; i <= 10; i++) {
            table.mettreAJour(i, -18.0 - i * 0.1, 47.0 + i * 0.1,
                System.currentTimeMillis());
        }
        assertEquals(10, table.getTaille());

        for (int i = 1; i <= 10; i++) {
            TableHachageGPS.EntreeGPS e = table.getPosition(i);
            assertNotNull(e, "Bateau " + i + " doit etre retrouve");
            assertEquals(i, e.idBateau);
        }
    }

    @Test
    @DisplayName("T12 - Rehachage automatique")
    void testRehachage() {
        int capaciteInitiale = table.getCapacite();
        // Insérer assez pour déclencher rehachage (> 75% de capacité)
        for (int i = 1; i <= 15; i++) {
            table.mettreAJour(i * 100, -18.0, 47.0, i);
        }
        assertTrue(table.getCapacite() > capaciteInitiale,
            "La capacite doit avoir double apres rehachage");
        assertEquals(15, table.getTaille());
    }

    @Test
    @DisplayName("T13 - Bateau inexistant retourne null")
    void testBateauInexistant() {
        table.mettreAJour(1, -18.0, 47.0, 1000L);
        assertNull(table.getPosition(999));
        assertNull(table.getPosition(0));
        assertNull(table.getPosition(-1));
    }
}