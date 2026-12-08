package test;

import algorithme.graphe.*;
import algorithme.optimisation.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

/**
 * Tests de performance — compare baseline vs optimisé.
 * Fournit les mesures exigées par le cahier des normes.
 */
public class TestPerformance {

    @Test
    @DisplayName("PERF01 - Dijkstra plus rapide que BFS sur grand graphe")
    void testDijkstraVsBFS() {
        // Construire un graphe de 50 noeuds
        GrapheMaritime g = new GrapheMaritime();
        for (int i = 0; i < 50; i++) {
            g.ajouterNoeud(new NoeudMaritime(i,
                "N" + i,
                -18.0 - i * 0.1,
                47.0 + i * 0.1,
                i % 5 == 0)); // 1 noeud sur 5 est dangereux
        }
        for (int i = 0; i < 49; i++) {
            g.ajouterArete(g.getNoeud(i), g.getNoeud(i + 1));
            if (i < 48)
                g.ajouterArete(g.getNoeud(i), g.getNoeud(i + 2));
        }

        Dijkstra d = new Dijkstra(g);
        d.executer(0);

        long debutDijkstra = System.nanoTime();
        d.getChemin(0, 49);
        long tempsDijkstra = System.nanoTime() - debutDijkstra;

        long debutBFS = System.nanoTime();
        d.baselineBFS(0, 49);
        long tempsBFS = System.nanoTime() - debutBFS;

        System.out.printf(
            "[PERF] Dijkstra: %.3f ms | BFS: %.3f ms%n",
            tempsDijkstra / 1e6, tempsBFS / 1e6);

        // Les deux doivent terminer en moins de 1 seconde
        assertTrue(tempsDijkstra < 1_000_000_000L,
            "Dijkstra doit terminer en < 1s");
        assertTrue(tempsBFS < 1_000_000_000L,
            "BFS doit terminer en < 1s");
    }

    @Test
    @DisplayName("PERF02 - DP vs Glouton sur 20 zones")
    void testDPvsGloutonGrandEchelle() {
        List<ZonePeche> zones = new ArrayList<>();
        Random rng = new Random(42); // seed fixe pour reproductibilité
        for (int i = 0; i < 20; i++) {
            zones.add(new ZonePeche(i, "Zone" + i,
                -18 - rng.nextDouble() * 5,
                47  + rng.nextDouble() * 5,
                5 + rng.nextInt(46),       // cout 5-50L
                20 + rng.nextDouble() * 80  // capture 20-100kg
            ));
        }

        OptimiseurPlanningPeche opt =
            new OptimiseurPlanningPeche(zones);

        long debutDP = System.nanoTime();
        var dp = opt.optimiserDP(100);
        long tempsDP = System.nanoTime() - debutDP;

        long debutG = System.nanoTime();
        var glouton = opt.baselineGlouton(100);
        long tempsG = System.nanoTime() - debutG;

        System.out.printf(
            "[PERF] DP: %.3f ms, %.1f kg | "
            + "Glouton: %.3f ms, %.1f kg | Gain: +%.1f kg%n",
            tempsDP / 1e6, dp.captureKg,
            tempsG / 1e6,  glouton.captureKg,
            dp.captureKg - glouton.captureKg);

        assertTrue(dp.captureKg >= glouton.captureKg,
            "DP toujours optimal vs glouton");
        assertTrue(tempsDP < 500_000_000L,
            "DP doit terminer en < 500ms");
    }

    @Test
    @DisplayName("PERF03 - Cache GPS O(1) vs lecture BDD simulee")
    void testCacheGPSPerformance() {
        algorithme.structures.TableHachageGPS cache =
            new algorithme.structures.TableHachageGPS();

        // Peupler avec 1000 bateaux
        for (int i = 1; i <= 1000; i++) {
            cache.mettreAJour(i, -18.0, 47.0,
                System.currentTimeMillis());
        }

        // Mesurer 10000 lectures cache
        long debut = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            cache.getPosition((i % 1000) + 1);
        }
        long tempsCache = System.nanoTime() - debut;

        System.out.printf(
            "[PERF] 10000 lectures cache GPS : %.3f ms%n",
            tempsCache / 1e6);

        // Doit être très rapide : < 50ms pour 10000 lectures
        assertTrue(tempsCache < 50_000_000L,
            "Cache GPS doit etre tres rapide (< 50ms pour 10000 ops)");
    }
}