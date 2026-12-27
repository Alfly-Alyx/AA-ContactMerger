package aa.contactmerger.ui.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;

import org.junit.Test;

public class RootContactTest {

    private static ArrayList<MergeContact> group(long rootId, long... ids) {
        RootContact root = new RootContact();
        root.id = rootId;
        ArrayList<MergeContact> model = new ArrayList<>();
        model.add(root);
        for (long id : ids) {
            MergeContact c = new MergeContact();
            c.id = id;
            c.root = root;
            root.contacts.add(c);
            model.add(c);
        }
        return model;
    }

    @Test
    public void missingRootIsReplacedByTheNextContact() {
        ArrayList<MergeContact> model = group(1, 2, 3);

        RootContact.removeMissing(model, 0);

        assertEquals(2, model.size());
        RootContact root = (RootContact) model.get(0);
        assertEquals(2, root.id);
        assertEquals(1, root.contacts.size());
        assertSame(model.get(1), root.contacts.get(0));
        assertSame(root, model.get(1).root);
    }

    @Test
    public void groupLeftWithOneContactIsRemoved() {
        ArrayList<MergeContact> withoutRoot = group(1, 2);
        RootContact.removeMissing(withoutRoot, 0);
        assertTrue(withoutRoot.isEmpty());

        ArrayList<MergeContact> withoutMember = group(1, 2);
        RootContact.removeMissing(withoutMember, 1);
        assertTrue(withoutMember.isEmpty());
    }

    @Test
    public void missingMemberIsNoLongerMerged() {
        ArrayList<MergeContact> model = group(1, 2, 3);

        RootContact.removeMissing(model, 1);

        assertEquals(2, model.size());
        assertEquals(1, ((RootContact) model.get(0)).contacts.size());
    }
}
