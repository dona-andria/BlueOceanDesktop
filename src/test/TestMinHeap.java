package test;

import algorithme.structures.MinHeap;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class TestMinHeap {

    private MinHeap heap;

    @BeforeEach
    void setUp() { heap = new MinHeap(20); }

    @Test
    @DisplayName("T01 - Tas vide au départ")
    void testVideInitial() {
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
    }

    @Test
    @DisplayName("T02 - Insert simple + extractMin")
    void testInsertExtract() {
        heap.insert(1, 5.0);
        heap.insert(2, 2.0);
        heap.insert(3, 8.0);

        assertEquals(3, heap.size());
        assertEquals(2, heap.peekId());      // minimum = id 2 (dist 2.0)
        assertEquals(2.0, heap.peekDist(), 0.001);
    }

    @Test
    @DisplayName("T03 - ExtractMin retourne le minimum")
    void testExtractMinCorrect() {
        heap.insert(10, 15.0);
        heap.insert(20, 3.0);
        heap.insert(30, 7.0);

        int[] min = heap.extractMin();
        assertEquals(20, min[0]); // id 20 avait distance 3.0

        // Après extraction, suivant minimum = id 30 (dist 7.0)
        assertEquals(30, heap.peekId());
        assertEquals(2, heap.size());
    }

    @Test
    @DisplayName("T04 - Ordre correct sur plusieurs insertions")
    void testOrdreCorrect() {
        double[] distances = {9.0, 4.0, 7.0, 1.0, 6.0, 3.0};
        double[] triees    = {1.0, 3.0, 4.0, 6.0, 7.0, 9.0};

        for (int i = 0; i < distances.length; i++) {
            heap.insert(i, distances[i]);
        }

        for (double expected : triees) {
            assertEquals(expected, heap.peekDist(), 0.001);
            heap.extractMin();
        }
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("T05 - Exception si heap plein")
    void testCapaciteMax() {
        MinHeap petitHeap = new MinHeap(3);
        petitHeap.insert(1, 1.0);
        petitHeap.insert(2, 2.0);
        petitHeap.insert(3, 3.0);
        assertThrows(RuntimeException.class,
            () -> petitHeap.insert(4, 4.0));
    }

    @Test
    @DisplayName("T06 - Exception extractMin sur heap vide")
    void testExtractVide() {
        assertThrows(RuntimeException.class,
            () -> heap.extractMin());
    }

    @Test
    @DisplayName("T07 - Un seul élément")
    void testUnSeulElement() {
        heap.insert(42, 99.0);
        assertFalse(heap.isEmpty());
        assertEquals(42, heap.peekId());
        heap.extractMin();
        assertTrue(heap.isEmpty());
    }
}