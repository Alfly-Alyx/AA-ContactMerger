package aa.contactmerger.contacts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import android.content.ContentProviderClient;
import android.content.ContentProviderOperation;
import android.content.OperationApplicationException;
import android.database.Cursor;
import android.os.RemoteException;
import android.provider.ContactsContract.AggregationExceptions;
import android.provider.ContactsContract.RawContacts;
import android.util.Log;

import aa.contactmerger.log.Database;

/**
 * Joins several contacts into one, then reads the contacts provider again to
 * check that they really were joined.
 */
public class ContactJoiner {

    private static final String TAG = "AA-ContactMerger/Joiner";

    /** Small batches, larger ones may stall the UI (ANR). */
    private static final int BATCH_SIZE = 10;

    private static final int MAX_ATTEMPTS = 3;

    public enum Status {
        /** All raw contacts now belong to the same contact. */
        JOINED,
        /** Fewer than two of the contacts still exist. */
        MISSING,
        /** The provider refused the change or left the contacts apart. */
        FAILED
    }

    public static class Result {
        public final Status status;
        /** The changes accepted by the provider, needed to undo them. */
        public final List<Database.Change> changes;

        Result(Status status, List<Database.Change> changes) {
            this.status = status;
            this.changes = changes;
        }
    }

    private final ContentProviderClient provider;
    private final ContactDataMapper mapper;

    public ContactJoiner(ContentProviderClient provider, ContactDataMapper mapper) {
        this.provider = provider;
        this.mapper = mapper;
    }

    public Result join(long... contactIds) {
        ArrayList<Long> raw = new ArrayList<>();
        int found = 0;
        try {
            for (long id : contactIds) {
                List<Long> ids = queryIds(RawContacts._ID, RawContacts.CONTACT_ID + "=" + id);
                if (ids.isEmpty()) {
                    Log.w(TAG, "Contact " + id + " no longer exists");
                    continue;
                }
                found++;
                raw.addAll(ids);
            }
        } catch (RemoteException | RuntimeException e) {
            Log.e(TAG, "Cannot query raw contacts", e);
            return new Result(Status.FAILED, new ArrayList<>());
        }
        if (found < 2) {
            return new Result(Status.MISSING, new ArrayList<>());
        }

        ArrayList<Database.Change> pending = new ArrayList<>();
        for (int i = 0; i < raw.size(); i++) {
            for (int j = i + 1; j < raw.size(); j++) {
                pending.add(newChange(raw.get(i), raw.get(j)));
            }
        }

        ArrayList<Database.Change> all = new ArrayList<>(pending);
        HashSet<Database.Change> applied = new HashSet<>();
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            for (int start = 0; start < all.size(); start += BATCH_SIZE) {
                List<Database.Change> batch =
                        all.subList(start, Math.min(start + BATCH_SIZE, all.size()));
                if (apply(batch)) applied.addAll(batch);
            }
            if (isJoined(raw)) {
                return new Result(Status.JOINED, inOrder(pending, applied));
            }
            Log.w(TAG, "Contacts are still apart after attempt " + attempt);
            // The provider aggregates after each pair, so the order matters.
            Collections.reverse(all);
        }
        return new Result(Status.FAILED, inOrder(pending, applied));
    }

    private static List<Database.Change> inOrder(
            List<Database.Change> changes, HashSet<Database.Change> applied) {
        ArrayList<Database.Change> result = new ArrayList<>(changes);
        result.retainAll(applied);
        return result;
    }

    private Database.Change newChange(long a, long b) {
        Database.Change change = new Database.Change();
        change.rawContactId1 = Math.min(a, b);
        change.rawContactId2 = Math.max(a, b);
        change.oldValue = mapper.getAggregationMode(change.rawContactId1, change.rawContactId2);
        if (change.oldValue == AggregationExceptions.TYPE_AUTOMATIC) {
            change.oldValue = mapper.getAggregationMode(change.rawContactId2, change.rawContactId1);
        }
        change.newValue = AggregationExceptions.TYPE_KEEP_TOGETHER;
        return change;
    }

    private boolean apply(List<Database.Change> changes) {
        ArrayList<ContentProviderOperation> ops = new ArrayList<>(changes.size());
        for (Database.Change change : changes) {
            ops.add(ContentProviderOperation.newUpdate(AggregationExceptions.CONTENT_URI)
                    .withValue(AggregationExceptions.TYPE, change.newValue)
                    .withValue(AggregationExceptions.RAW_CONTACT_ID1, change.rawContactId1)
                    .withValue(AggregationExceptions.RAW_CONTACT_ID2, change.rawContactId2)
                    .build());
        }
        try {
            provider.applyBatch(ops);
            return true;
        } catch (OperationApplicationException | RemoteException | RuntimeException e) {
            Log.e(TAG, "Cannot apply aggregation exceptions", e);
            return false;
        }
    }

    private boolean isJoined(List<Long> raw) {
        StringBuilder in = new StringBuilder();
        for (long id : raw) {
            if (in.length() > 0) in.append(',');
            in.append(id);
        }
        try {
            List<Long> contacts = queryIds(RawContacts.CONTACT_ID,
                    RawContacts._ID + " IN (" + in + ")");
            return new HashSet<>(contacts).size() == 1;
        } catch (RemoteException | RuntimeException e) {
            Log.e(TAG, "Cannot check the merged contact", e);
            return false;
        }
    }

    private List<Long> queryIds(String column, String selection) throws RemoteException {
        ArrayList<Long> result = new ArrayList<>();
        Cursor cursor = provider.query(
                RawContacts.CONTENT_URI, new String[]{column}, selection, null, null);
        if (cursor == null) throw new RemoteException("No answer from the contacts provider");
        try {
            while (cursor.moveToNext()) {
                // a raw contact being deleted no longer has a contact
                if (!cursor.isNull(0)) result.add(cursor.getLong(0));
            }
        } finally {
            cursor.close();
        }
        return result;
    }
}
