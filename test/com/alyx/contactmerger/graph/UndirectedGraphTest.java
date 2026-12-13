package com.alyx.contactmerger.graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class UndirectedGraphTest {

    @Test
    public void edgesAreUndirected() {
        UndirectedGraph<Long, Double> graph = new UndirectedGraph<>();
        graph.setEdge(1L, 2L, 0.5);

        assertEquals(0.5, graph.getEdge(1L, 2L), 0.0);
        assertEquals(0.5, graph.getEdge(2L, 1L), 0.0);
    }

    @Test
    public void missingEdgeIsNull() {
        UndirectedGraph<Long, Double> graph = new UndirectedGraph<>();
        graph.setEdge(1L, 2L, 0.5);

        assertNull(graph.getEdge(1L, 3L));
    }

    @Test
    public void setEdgeOverwritesValueRegardlessOfDirection() {
        UndirectedGraph<Long, Double> graph = new UndirectedGraph<>();
        graph.setEdge(1L, 2L, 0.5);
        graph.setEdge(2L, 1L, 1.5);

        List<UndirectedGraph.Edge<Long, Double>> edges = graph.edgeSet();
        assertEquals(1, edges.size());
        assertEquals(1.5, edges.get(0).e, 0.0);
    }

    @Test
    public void edgeSetListsAllEdgesWithTheirNodes() {
        UndirectedGraph<Long, Double> graph = new UndirectedGraph<>();
        graph.setEdge(10L, 20L, 1.0);
        graph.setEdge(20L, 30L, 2.0);

        List<UndirectedGraph.Edge<Long, Double>> edges = graph.edgeSet();
        assertEquals(2, edges.size());
        double total = 0;
        for (UndirectedGraph.Edge<Long, Double> edge : edges) {
            total += edge.e;
            if (edge.e == 1.0) {
                assertEquals(10L, (long) edge.a);
                assertEquals(20L, (long) edge.b);
            } else {
                assertEquals(20L, (long) edge.a);
                assertEquals(30L, (long) edge.b);
            }
        }
        assertEquals(3.0, total, 0.0);
    }
}
