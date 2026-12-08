package test;

import org.junit.platform.suite.api.*;

@Suite
@SelectClasses({
    TestMinHeap.class,
    TestTableHachageGPS.class,
    TestGrapheMaritime.class,
    TestDijkstra.class,
    TestOptimiseurPlanning.class,
    TestPerformance.class
})
public class TestSuiteBlueOcean {
    // Lance tous les tests en une seule commande
}