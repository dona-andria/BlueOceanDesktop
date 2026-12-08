package algorithme.optimisation;

import java.util.*;

/**
 * Optimisation du planning de pêche par Programmation Dynamique.
 *
 * PROBLÈME FORMALISÉ (variante du Sac à dos 0/1) :
 *   Données  : n zones de pêche, budget carburant B litres
 *   Contrainte : sum(coutCarburant[i] * xi) ≤ B,  xi ∈ {0,1}
 *   Objectif : maximiser sum(captureAttendue[i] * xi)
 *
 * ALGORITHME — Programmation Dynamique :
 *   dp[i][c] = capture max en utilisant les zones 0..i-1
 *              avec un budget carburant de c litres
 *
 *   Récurrence :
 *     dp[0][c] = 0 pour tout c
 *     dp[i][c] = dp[i-1][c]                              si cout[i] > c
 *              = max(dp[i-1][c],
 *                    dp[i-1][c - cout[i]] + cap[i])      sinon
 *
 * COMPLEXITÉ :
 *   Temps   : O(n × B) — pseudo-polynomial
 *   Mémoire : O(n × B) — optimisable à O(B) avec tableau 1D
 *
 * BASELINE :
 *   Algorithme glouton (trier par ratio cap/cout) : O(n log n)
 *   → sous-optimal mais rapide, utilisé pour comparaison
 */
public class OptimiseurPlanningPeche {

    private List<ZonePeche> zones;

    public OptimiseurPlanningPeche(List<ZonePeche> zones) {
        // Ne garder que les zones disponibles (sans alerte météo)
        this.zones = new ArrayList<>();
        for (ZonePeche z : zones) {
            if (z.isDisponible()) this.zones.add(z);
        }
    }

    /**
     * Résout le problème par Programmation Dynamique.
     * Complexité : O(n × budgetMax)
     *
     * @param budgetCarburant budget total en litres
     * @return résultat avec zones sélectionnées + capture totale
     */
    public ResultatPlanning optimiserDP(int budgetCarburant) {
        int n = zones.size();
        if (n == 0 || budgetCarburant <= 0) {
            return new ResultatPlanning(new ArrayList<>(), 0.0, 0, "DP");
        }

        long debut = System.nanoTime();

        // Table DP : dp[i][c] = capture max avec zones 0..i, budget c
        double[][] dp = new double[n + 1][budgetCarburant + 1];

        for (int i = 1; i <= n; i++) {
            ZonePeche z = zones.get(i - 1);
            int    cout = z.getCoutCarburant();
            double cap  = z.getCaptureAttendue();

            for (int c = 0; c <= budgetCarburant; c++) {
                // Ne pas prendre la zone i
                dp[i][c] = dp[i - 1][c];
                // Prendre la zone i si possible
                if (cout <= c) {
                    double avecZone = dp[i - 1][c - cout] + cap;
                    if (avecZone > dp[i][c]) {
                        dp[i][c] = avecZone;
                    }
                }
            }
        }

        long fin = System.nanoTime();

        // Reconstruction des zones sélectionnées (remontée du tableau DP)
        List<ZonePeche> selection = new ArrayList<>();
        int c = budgetCarburant;
        for (int i = n; i >= 1; i--) {
            if (dp[i][c] != dp[i - 1][c]) {
                selection.add(0, zones.get(i - 1));
                c -= zones.get(i - 1).getCoutCarburant();
            }
        }

        double captureMax = dp[n][budgetCarburant];
        System.out.println("[DP] Execution : "
            + ((fin - debut) / 1_000_000.0) + " ms"
            + " | Capture max : " + captureMax + " kg");

        return new ResultatPlanning(selection, captureMax,
            fin - debut, "Programmation Dynamique");
    }

    /**
     * BASELINE : Algorithme glouton (tri par ratio capture/carburant).
     * Complexité : O(n log n) — rapide mais sous-optimal.
     * Sert de comparaison avec la solution DP.
     */
    public ResultatPlanning baselineGlouton(int budgetCarburant) {
        long debut = System.nanoTime();

        // Copier et trier par ratio décroissant
        List<ZonePeche> triees = new ArrayList<>(zones);
        triees.sort((a, b) -> Double.compare(
            (double) b.getCaptureAttendue() / b.getCoutCarburant(),
            (double) a.getCaptureAttendue() / a.getCoutCarburant()
        ));

        List<ZonePeche> selection = new ArrayList<>();
        int    budgetRestant = budgetCarburant;
        double captureTotal  = 0.0;

        for (ZonePeche z : triees) {
            if (z.getCoutCarburant() <= budgetRestant) {
                selection.add(z);
                budgetRestant -= z.getCoutCarburant();
                captureTotal  += z.getCaptureAttendue();
            }
        }

        long fin = System.nanoTime();
        System.out.println("[Glouton Baseline] Execution : "
            + ((fin - debut) / 1_000_000.0) + " ms"
            + " | Capture : " + captureTotal + " kg");

        return new ResultatPlanning(selection, captureTotal,
            fin - debut, "Glouton (baseline)");
    }

    /**
     * Compare DP vs Glouton et affiche le tableau de résultats.
     * Indispensable pour le dossier algorithmique (exigence du projet).
     */
    public void comparerBaselineVsOptimise(int budgetCarburant) {
        System.out.println("\n=== COMPARAISON BASELINE VS OPTIMISE ===");
        System.out.printf("Budget carburant : %d litres | "
            + "Zones disponibles : %d%n%n", budgetCarburant, zones.size());

        ResultatPlanning glouton = baselineGlouton(budgetCarburant);
        ResultatPlanning dp      = optimiserDP(budgetCarburant);

        System.out.println("+------------------+----------+----------+");
        System.out.println("| Algorithme       | Capture  | Temps    |");
        System.out.println("+------------------+----------+----------+");
        System.out.printf ("| Glouton (base.)  | %6.1f kg | %5.2f ms |%n",
            glouton.captureKg,
            glouton.tempsNs / 1_000_000.0);
        System.out.printf ("| DP (optimise)    | %6.1f kg | %5.2f ms |%n",
            dp.captureKg,
            dp.tempsNs / 1_000_000.0);
        System.out.println("+------------------+----------+----------+");
        System.out.printf ("| Gain capture     | +%.1f kg             |%n",
            dp.captureKg - glouton.captureKg);
        System.out.println("=========================================\n");
    }

    // ── Classe résultat ───────────────────────────────────────────────
    public static class ResultatPlanning {
        public final List<ZonePeche> zonesSelectionnees;
        public final double          captureKg;
        public final long            tempsNs;
        public final String          algorithme;

        public ResultatPlanning(List<ZonePeche> zones, double captureKg,
                                long tempsNs, String algorithme) {
            this.zonesSelectionnees = zones;
            this.captureKg          = captureKg;
            this.tempsNs            = tempsNs;
            this.algorithme         = algorithme;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("[").append(algorithme).append("] ")
              .append(String.format("%.1f kg | ", captureKg))
              .append(tempsNs / 1_000_000.0).append(" ms | Zones : ");
            for (ZonePeche z : zonesSelectionnees) {
                sb.append(z.getNom()).append(" ");
            }
            return sb.toString();
        }
    }
}