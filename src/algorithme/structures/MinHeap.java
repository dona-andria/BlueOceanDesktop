package algorithme.structures;

/**
 * Tas binaire minimum (Min-Heap) implémenté manuellement.
 * Utilisé par Dijkstra pour extraire le noeud de distance minimale.
 *
 * Structure : tableau de paires (idNoeud, distance).
 * Complexité :
 *   - insert()    : O(log n)
 *   - extractMin(): O(log n)
 *   - isEmpty()   : O(1)
 */
public class MinHeap {

    private int[][] heap;   // heap[i] = {idNoeud, distance * 1000 (int)}
    private double[] dist;  // distances réelles
    private int size;
    private int capacity;

    public MinHeap(int capacity) {
        this.capacity = capacity;
        this.heap     = new int[capacity][2];
        this.dist     = new double[capacity];
        this.size     = 0;
    }

    public void insert(int idNoeud, double distance) {
        if (size >= capacity) {
            throw new RuntimeException("MinHeap plein");
        }
        heap[size][0] = idNoeud;
        dist[size]    = distance;
        size++;
        remonter(size - 1);
    }

    public int[] extractMin() {
        if (isEmpty()) throw new RuntimeException("MinHeap vide");
        int[] min = { heap[0][0] };
        double minDist = dist[0];

        // Remplacer racine par le dernier élément
        heap[0] = heap[size - 1];
        dist[0] = dist[size - 1];
        size--;
        descendre(0);

        return new int[]{ min[0], (int)(minDist) };
    }

    public double extractMinWithDist() {
        if (isEmpty()) throw new RuntimeException("MinHeap vide");
        return dist[0];
    }

    public int peekId() {
        if (isEmpty()) throw new RuntimeException("MinHeap vide");
        return heap[0][0];
    }

    public double peekDist() {
        if (isEmpty()) return Double.MAX_VALUE;
        return dist[0];
    }

    public boolean isEmpty() { return size == 0; }
    public int size()        { return size; }

    // Remonte l'élément à l'index i si plus petit que son parent
    private void remonter(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (dist[i] < dist[parent]) {
                echanger(i, parent);
                i = parent;
            } else break;
        }
    }

    // Descend l'élément à l'index i vers ses enfants
    private void descendre(int i) {
        while (true) {
            int gauche = 2 * i + 1;
            int droite = 2 * i + 2;
            int min    = i;

            if (gauche < size && dist[gauche] < dist[min]) min = gauche;
            if (droite < size && dist[droite] < dist[min]) min = droite;

            if (min != i) {
                echanger(i, min);
                i = min;
            } else break;
        }
    }

    private void echanger(int i, int j) {
        int[]  tmpH = heap[i]; heap[i] = heap[j]; heap[j] = tmpH;
        double tmpD = dist[i]; dist[i] = dist[j]; dist[j] = tmpD;
    }
}