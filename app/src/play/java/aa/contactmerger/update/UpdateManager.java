package aa.contactmerger.update;

import android.app.Activity;

/**
 * Google Play edition: Google Play installs the updates, and its policy forbids an
 * application from updating itself any other way. This class therefore does nothing.
 */
public final class UpdateManager {

    /** Whether the application looks for updates itself. */
    public static final boolean AVAILABLE = false;

    public UpdateManager(Activity activity) {
    }

    public void checkAutomatically() {
    }

    public void checkManually() {
    }
}
