package aa.contactmerger.ui;

import java.util.HashSet;

import android.content.ContentProviderClient;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import aa.contactmerger.R;
import aa.contactmerger.contacts.Contact;
import aa.contactmerger.contacts.ContactDataMapper;
import aa.contactmerger.contacts.ContactJoiner;
import aa.contactmerger.log.Database;

public class MergeThread extends Thread {

    private long[] id;
    private ContentProviderClient contactsProvider;
    protected final Context context;
    protected final ContactDataMapper mapper;

    public MergeThread(Context context, ContentProviderClient contactsProviderClient, ContactDataMapper mapper, long ... id) {
        this.contactsProvider = contactsProviderClient;
        this.context = context;
        this.mapper = mapper;
        this.id = id;
    }

    @Override
    public void run() {
        // give the UI some time to show up.
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Read the names first: the contact ids may no longer exist after the merge.
        String names = describe();

        ContactJoiner.Result result = new ContactJoiner(contactsProvider, mapper).join(id);
        if (!result.changes.isEmpty()) {
            Database.log(context, context.getString(R.string.history_action_merged, names),
                    result.changes.toArray(new Database.Change[0]));
        }
        switch (result.status) {
            case JOINED:
                break;
            case MISSING:
                showMessage(R.string.merge_contacts_missing, names);
                break;
            case FAILED:
                showMessage(R.string.merge_failed, names);
                break;
        }
    }

    private String describe() {
        HashSet<String> names = new HashSet<>();
        StringBuilder sb = new StringBuilder();
        for (long i : id) {
            Contact contact = mapper.getContactById(i, false, false);
            // contacts without a name have a null display name
            if (contact == null || contact.getDisplayName() == null) continue;
            if (!names.add(contact.getDisplayName().toLowerCase())) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(contact.getDisplayName());
        }
        return sb.length() > 0 ? sb.toString() : id.length + " contacts";
    }

    private void showMessage(int message, String names) {
        Context app = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(app, app.getString(message, names), Toast.LENGTH_LONG).show());
    }

}
