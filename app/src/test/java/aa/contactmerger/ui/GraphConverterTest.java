package aa.contactmerger.ui;

import static org.junit.Assert.assertEquals;

import android.content.ContentProviderClient;
import android.provider.ContactsContract;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

import aa.contactmerger.contacts.FakeContactsProvider;
import aa.contactmerger.graph.UndirectedGraph;
import aa.contactmerger.ui.model.MergeContact;
import aa.contactmerger.ui.model.RootContact;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GraphConverterTest {

    private FakeContactsProvider contacts;
    private final UndirectedGraph<Long, Double> graph = new UndirectedGraph<>();

    @Before
    public void setUp() {
        contacts = FakeContactsProvider.install();
    }

    /** Convert the graph and return the contact ids of each proposed group. */
    private List<TreeSet<Long>> groups() {
        ContentProviderClient client = RuntimeEnvironment.getApplication().getContentResolver()
                .acquireContentProviderClient(ContactsContract.AUTHORITY_URI);
        List<TreeSet<Long>> groups = new ArrayList<>();
        for (MergeContact c : GraphConverter.convert(graph, client)) {
            if (c instanceof RootContact) groups.add(new TreeSet<>());
            groups.get(groups.size() - 1).add(c.id);
        }
        return groups;
    }

    @Test
    public void linkedGroupsBecomeOneCompleteGroup() {
        for (long id = 1; id <= 6; id++) contacts.addContact(id, "Contact " + id, id * 10);
        // two groups of three, linked by contacts that are not their roots
        graph.setEdge(1L, 2L, 9.0);
        graph.setEdge(1L, 3L, 8.0);
        graph.setEdge(4L, 5L, 9.0);
        graph.setEdge(4L, 6L, 8.0);
        graph.setEdge(3L, 6L, 4.0);

        assertEquals(Arrays.asList(new TreeSet<>(Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L))), groups());
    }

    @Test
    public void groupsWithTheSameNameAreAllProposed() {
        for (long id = 1; id <= 4; id++) contacts.addContact(id, "Ada", id * 10);
        graph.setEdge(1L, 2L, 9.0);
        graph.setEdge(3L, 4L, 9.0);

        assertEquals(Arrays.asList(
                new TreeSet<>(Arrays.asList(1L, 2L)),
                new TreeSet<>(Arrays.asList(3L, 4L))), groups());
    }

    @Test
    public void contactsWithoutNameAreProposed() {
        for (long id = 1; id <= 4; id++) contacts.addContact(id, null, id * 10);
        graph.setEdge(1L, 2L, 9.0);
        graph.setEdge(3L, 4L, 9.0);

        assertEquals(2, groups().size());
    }
}
