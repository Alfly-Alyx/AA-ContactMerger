package aa.contactmerger.contacts;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.ContactsContract;

import org.robolectric.Robolectric;

/**
 * Minimal contacts provider backed by an in-memory database. Setting a "keep
 * together" exception moves both raw contacts to the same contact.
 */
public class FakeContactsProvider extends ContentProvider {

    public SQLiteDatabase db;
    /** Number of "keep together" updates to accept without joining anything. */
    public int ignoredUpdates;
    /** Number of updates to reject with an exception. */
    public int rejectedUpdates;

    public static FakeContactsProvider install() {
        return Robolectric.buildContentProvider(FakeContactsProvider.class)
                .create(ContactsContract.AUTHORITY).get();
    }

    @Override
    public boolean onCreate() {
        db = SQLiteDatabase.create(null);
        db.execSQL("CREATE TABLE contacts(_id INTEGER PRIMARY KEY, display_name, "
                + "display_name_alt, display_name_source, phonetic_name, phonetic_name_style, "
                + "photo_file_id, photo_id, photo_thumb_uri, photo_uri, sort_key_alt, sort_key)");
        db.execSQL("CREATE TABLE raw_contacts(_id INTEGER PRIMARY KEY, contact_id INTEGER, "
                + "account_name, account_type, sourceid, sync1, sync2, sync3, sync4)");
        db.execSQL("CREATE TABLE aggregation_exceptions(type INTEGER, raw_contact_id1 INTEGER, "
                + "raw_contact_id2 INTEGER, UNIQUE(raw_contact_id1, raw_contact_id2))");
        return true;
    }

    /** Add a contact made of the given raw contacts. */
    public void addContact(long id, String name, long... rawIds) {
        db.execSQL("INSERT INTO contacts(_id, display_name, sort_key) VALUES(?, ?, ?)",
                new Object[]{id, name, name});
        for (long raw : rawIds) {
            db.execSQL("INSERT INTO raw_contacts(_id, contact_id) VALUES(?, ?)",
                    new Object[]{raw, id});
        }
    }

    public long contactOf(long rawId) {
        try (Cursor c = db.rawQuery(
                "SELECT contact_id FROM raw_contacts WHERE _id=" + rawId, null)) {
            c.moveToFirst();
            return c.getLong(0);
        }
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        return db.query(uri.getLastPathSegment(), projection, selection, args, null, null, sort);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        if (rejectedUpdates > 0) {
            rejectedUpdates--;
            throw new IllegalStateException("rejected");
        }
        db.replaceOrThrow(uri.getLastPathSegment(), null, values);
        if (ignoredUpdates > 0) {
            ignoredUpdates--;
            return 1;
        }
        if (values.getAsInteger("type")
                == ContactsContract.AggregationExceptions.TYPE_KEEP_TOGETHER) {
            long target = contactOf(values.getAsLong("raw_contact_id1"));
            long old = contactOf(values.getAsLong("raw_contact_id2"));
            db.execSQL("UPDATE raw_contacts SET contact_id=" + target + " WHERE contact_id=" + old);
            if (old != target) db.execSQL("DELETE FROM contacts WHERE _id=" + old);
        }
        return 1;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }
}
