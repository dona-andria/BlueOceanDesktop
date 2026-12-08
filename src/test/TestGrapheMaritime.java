package test;

import algorithme.graphe.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class TestGrapheMaritime {

    @Test
    @DisplayName("T24 - Ajout noeuds et aretes compte correctement")
    void testAjoutNoeudEtArete() {
        GrapheMaritime g = new GrapheMaritime();
        NoeudMaritime a = new NoeudMaritime(1,"A",-18.0,47.0,false);
        NoeudMaritime b = new NoeudMaritime(2,"B",-19.0,48.0,false);
        NoeudMaritime c = new NoeudMaritime(3,"C",-17.0,49.0,false);

        g.ajouterNoeud(a); g.ajouterNoeud(b); g.ajouterNoeud(c);
        g.ajouterArete(a, b);
        g.ajouterArete(b, c);

        assertEquals(3, g.getNombreNoeuds());
        assertEquals(2, g.getNombreAretes());
    }

    @Test
    @DisplayName("T25 - Voisins corrects après ajout aretes")
    void testVoisinsCorrects() {
        GrapheMaritime g = new GrapheMaritime();
        NoeudMaritime a = new NoeudMaritime(1,"A",-18.0,47.0,false);
        NoeudMaritime b = new NoeudMaritime(2,"B",-19.0,48.0,false);

        g.ajouterNoeud(a); g.ajouterNoeud(b);
        g.ajouterArete(a, b);

        assertEquals(1, g.getVoisins(1).size(),
            "Noeud A doit avoir 1 voisin");
        assertEquals(2,
            g.getVoisins(1).get(0).getDestination().getId(),
            "Voisin de A doit etre B");
    }
}