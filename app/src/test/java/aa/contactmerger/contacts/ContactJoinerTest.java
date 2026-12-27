package aa.contactmerger.contacts;

import static org.junit.Assert.assertEquals;

import android.content.ContentProviderClient;
import android.provider.ContactsContract;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ContactJoinerTest {

    private FakeContactsProvider contacts;
    private ContactJoiner joiner;

    @Before
    public void setUp() {
        contacts = FakeContactsProvider.install();
        ContentProviderClient client = RuntimeEnvironment.getApplication().getContentResolver()
                .acquireContentProviderClient(ContactsContract.AUTHORITY_URI);
        joiner = new ContactJoiner(client, new ContactDataMapper(client));
    }

    @Test
    public void joinsAllRawContacts() {
        contacts.addContact(1, "Ada", 10, 11);
        contacts.addContact(2, "Ada L.", 20);
        contacts.addContact(3, null, 30);

        ContactJoiner.Result result = joiner.join(1, 2, 3);

        assertEquals(ContactJoiner.Status.JOINED, result.status);
        assertEquals(6, result.changes.size());
        for (long raw : new long[]{11, 20, 30}) {
            assertEquals(contacts.contactOf(10), contacts.contactOf(raw));
        }
    }

    @Test
    public void retriesWhenContactsAreStillApart() {
        contacts.addContact(1, "Ada", 10);
        contacts.addContact(2, "Ada", 20);
        contacts.ignoredUpdates = 1;

        assertEquals(ContactJoiner.Status.JOINED, joiner.join(1, 2).status);
    }

    @Test
    public void retriesWhenTheProviderRejectsTheChange() {
        contacts.addContact(1, "Ada", 10);
        contacts.addContact(2, "Ada", 20);
        contacts.rejectedUpdates = 1;

        ContactJoiner.Result result = joiner.join(1, 2);

        assertEquals(ContactJoiner.Status.JOINED, result.status);
        assertEquals(1, result.changes.size());
    }

    @Test
    public void reportsFailureWithoutChangesToUndo() {
        contacts.addContact(1, "Ada", 10);
        contacts.addContact(2, "Ada", 20);
        contacts.rejectedUpdates = Integer.MAX_VALUE;

        ContactJoiner.Result result = joiner.join(1, 2);

        assertEquals(ContactJoiner.Status.FAILED, result.status);
        assertEquals(0, result.changes.size());
    }

    @Test
    public void reportsContactsThatNoLongerExist() {
        contacts.addContact(1, "Ada", 10, 11);

        assertEquals(ContactJoiner.Status.MISSING, joiner.join(1, 2).status);
    }
}
