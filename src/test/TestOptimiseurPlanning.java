package test;

import algorithme.optimisation.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class TestOptimiseurPlanning {

    private List<ZonePeche> zones;

    @BeforeEach
    void setUp() {
        zones = new ArrayList<>();
        zones.add(new ZonePeche(1, "Zone A", -17.5, 50.5, 10, 60.0));
        zones.add(new ZonePeche(2, "Zone B", -18.0, 50.0, 20, 100.0));
        zones.add(new ZonePeche(3, "Zone C", -19.0, 49.0,  5, 40.0));
        zones.add(new ZonePeche(4, "Zone D", -20.0, 48.0, 15, 80.0));
        zones.add(new ZonePeche(5, "Zone E", -21.0, 47.0, 25, 110.0));
    }

    @Test
    @DisplayName("T25 - DP trouve capture maximale")
    void testDPOptimal() {
        OptimiseurPlanningPeche opt =
            new OptimiseurPlanningPeche(zones);
        var r = opt.optimiserDP(30);

        assertNotNull(r);
        assertTrue(r.captureKg > 0);
        // Budget 30L : optimal = Zone A(10L,60kg) + Zone D(15kg,80kg)
        // + Zone C(5L,40kg) = 30L → 180 kg
        assertEquals(180.0, r.captureKg, 0.001,
            "DP doit trouver 180 kg pour budget 30L");
    }

    @Test
    @DisplayName("T26 - DP >= Glouton baseline")
    void testDPMeilleurOuEgalGlouton() {
        OptimiseurPlanningPeche opt =
            new OptimiseurPlanningPeche(zones);

        var dp      = opt.optimiserDP(30);
        var glouton = opt.baselineGlouton(30);

        assertTrue(dp.captureKg >= glouton.captureKg,
            "DP doit etre optimal vs glouton");
    }

    @Test
    @DisplayName("T27 - Budget zero donne capture zero")
    void testBudgetZero() {
        OptimiseurPlanningPeche opt =
            new OptimiseurPlanningPeche(zones);
        var r = opt.optimiserDP(0);

        assertEquals(0.0, r.captureKg, 0.001);
        assertTrue(r.zonesSelectionnees.isEmpty());
    }

    @Test
    @DisplayName("T28 - Budget insuffisant pour toute zone")
    void testBudgetInsuffisant() {
        OptimiseurPlanningPeche opt =
            new OptimiseurPlanningPeche(zones);
        var r = opt.optimiserDP(4); // toutes les zones coûtent >= 5L

        assertEquals(0.0, r.captureKg, 0.001);
    }

    @Test
    @DisplayName("T29 - Zones fermées exclues du calcul")
    void testZonesFermees() {
        zones.get(0).setDisponible(false); // fermer Zone A
        zones.get(1).setDisponible(false); // fermer Zone B

        OptimiseurPlanningPeche opt =
            new OptimiseurPlanningPeche(zones);
        var r = opt.optimiserDP(30);

        for (ZonePeche z : r.zonesSelectionnees) {
            assertNotEquals("Zone A", z.getNom(),
                "Zone A fermee ne doit pas etre selectionnee");
            assertNotEquals("Zone B", z.getNom(),
                "Zone B fermee ne doit pas etre selectionnee");
        }
    }

    @Test
    @DisplayName("T30 - Liste vide = capture zero")
    void testListeVide() {
        OptimiseurPlanningPeche opt =
            new OptimiseurPlanningPeche(new ArrayList<>());
        var r = opt.optimiserDP(100);

        assertEquals(0.0, r.captureKg, 0.001);
        assertTrue(r.zonesSelectionnees.isEmpty());
    }
}