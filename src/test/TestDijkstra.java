package test;

import algorithme.graphe.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class TestDijkstra {

    private GrapheMaritime graphe;

    @BeforeEach
    void setUp() {
        graphe = new GrapheMaritime();

        NoeudMaritime n1 = new NoeudMaritime(1,"A",-18.0,47.0,false);
        NoeudMaritime n2 = new NoeudMaritime(2,"B",-18.5,47.5,false);
        NoeudMaritime n3 = new NoeudMaritime(3,"C",-19.0,48.0,false);
        NoeudMaritime n4 = new NoeudMaritime(4,"D",-19.5,48.5,false);
        NoeudMaritime n5 = new NoeudMaritime(5,"E",-20.0,49.0,true); // danger

        graphe.ajouterNoeud(n1); graphe.ajouterNoeud(n2);
        graphe.ajouterNoeud(n3); graphe.ajouterNoeud(n4);
        graphe.ajouterNoeud(n5);

        graphe.ajouterArete(n1, n2);
        graphe.ajouterArete(n2, n3);
        graphe.ajouterArete(n3, n4);
        graphe.ajouterArete(n1, n5); // route directe mais dangereuse
        graphe.ajouterArete(n5, n4); // via zone danger
    }

    @Test
    @DisplayName("T20 - Dijkstra trouve un chemin valide")
    void testCheminTrouve() {
        Dijkstra d = new Dijkstra(graphe);
        d.executer(1);
        Dijkstra.ResultatChemin r = d.getChemin(1, 4);

        assertNotNull(r.chemin);
        assertFalse(r.chemin.isEmpty());
        assertEquals(1, r.chemin.get(0));  // commence en source
        assertEquals(4, r.chemin.get(r.chemin.size() - 1)); // finit en dest
    }

    @Test
    @DisplayName("T21 - Dijkstra évite la zone dangereuse")
    void testEviteDanger() {
        Dijkstra d = new Dijkstra(graphe);
        d.executer(1);
        Dijkstra.ResultatChemin r = d.getChemin(1, 4);

        // Le chemin optimal doit passer par 2,3 et éviter 5 (danger)
        assertNotNull(r.chemin);
        assertFalse(r.chemin.contains(5),
            "Le chemin doit eviter le noeud 5 (danger)");
    }

    @Test
    @DisplayName("T22 - Source == Destination")
    void testSourceEgaleDest() {
        Dijkstra d = new Dijkstra(graphe);
        d.executer(1);
        Dijkstra.ResultatChemin r = d.getChemin(1, 1);

        assertNotNull(r.chemin);
        assertEquals(1, r.chemin.size());
        assertEquals(0.0, r.poidsTotalKm, 0.001);
    }

    @Test
    @DisplayName("T23 - Dijkstra < BFS baseline en qualite")
    void testDijkstraMeilleurQueBFS() {
        Dijkstra d = new Dijkstra(graphe);
        d.executer(1);

        Dijkstra.ResultatChemin optimise = d.getChemin(1, 4);
        Dijkstra.ResultatChemin baseline = d.baselineBFS(1, 4);

        assertNotNull(optimise.chemin);
        assertNotNull(baseline.chemin);

        // Dijkstra doit trouver un chemin de poids ≤ BFS
        assertTrue(optimise.poidsTotalKm <= baseline.poidsTotalKm,
            "Dijkstra doit etre au moins aussi bon que BFS");
    }

    @Test
    @DisplayName("T24 - Exception si executer() non appelé")
    void testExceptionSansExecution() {
        Dijkstra d = new Dijkstra(graphe);
        assertThrows(IllegalStateException.class,
            () -> d.getChemin(1, 4));
    }
}