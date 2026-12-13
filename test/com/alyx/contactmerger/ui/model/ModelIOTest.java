package com.alyx.contactmerger.ui.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ModelIOTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private static ArrayList<MergeContact> sampleModel() {
        RootContact root = new RootContact();
        root.id = 1;
        root.sortName = "Dupont Jean";
        MergeContact child = new MergeContact();
        child.id = 2;
        child.root = root;
        root.contacts.add(child);

        ArrayList<MergeContact> model = new ArrayList<>();
        model.add(root);
        model.add(child);
        return model;
    }

    @Test
    public void storeThenLoadPreservesModel() throws IOException {
        File file = tmp.newFile("model.kryo.gz");
        ModelIO.store(sampleModel(), file);

        ArrayList<MergeContact> loaded = ModelIO.load(file);

        assertEquals(2, loaded.size());
        RootContact root = (RootContact) loaded.get(0);
        assertEquals(1, root.id);
        assertEquals("Dupont Jean", root.sortName);
        assertEquals(1, root.contacts.size());
        MergeContact child = loaded.get(1);
        assertEquals(2, child.id);
        // les références partagées sont conservées
        assertSame(root, child.root);
        assertSame(child, root.contacts.get(0));
    }

    @Test
    public void generateProducesLoadableBytes() throws IOException {
        File file = tmp.newFile("model.kryo.gz");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(ModelIO.generate(sampleModel()));
        }
        assertEquals(2, ModelIO.load(file).size());
    }

    @Test
    public void corruptedFileIsDeletedAndReported() throws IOException {
        File file = tmp.newFile("model.kryo.gz");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[]{1, 2, 3, 4});
        }
        try {
            ModelIO.load(file);
            fail("IOException attendue");
        } catch (IOException expected) {
            // attendu
        }
        assertFalse(file.exists());
    }

    @Test(expected = FileNotFoundException.class)
    public void missingFileThrowsFileNotFound() throws IOException {
        ModelIO.load(new File(tmp.getRoot(), "absent.kryo.gz"));
    }
}
