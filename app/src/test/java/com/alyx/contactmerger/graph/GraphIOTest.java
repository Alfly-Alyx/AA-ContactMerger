package com.alyx.contactmerger.graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GraphIOTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void storeThenLoadPreservesEdges() throws IOException {
        UndirectedGraph<Long, Double> graph = new UndirectedGraph<>();
        graph.setEdge(1L, 2L, 0.75);
        graph.setEdge(2L, 3L, 1.25);
        File file = tmp.newFile("graph.kryo.gz");

        GraphIO.store(graph, file);
        UndirectedGraph<Long, Double> loaded = GraphIO.load(file);

        assertEquals(2, loaded.edgeSet().size());
        assertEquals(0.75, loaded.getEdge(2L, 1L), 0.0);
        assertEquals(1.25, loaded.getEdge(3L, 2L), 0.0);
        assertNull(loaded.getEdge(1L, 3L));
    }

    @Test
    public void corruptedFileIsDeletedAndReported() throws IOException {
        File file = tmp.newFile("graph.kryo.gz");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[]{1, 2, 3, 4});
        }
        try {
            GraphIO.load(file);
            fail("IOException attendue");
        } catch (IOException expected) {
            // attendu
        }
        assertFalse(file.exists());
    }
}
