package aa.contactmerger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

import aa.contactmerger.update.UpdateManager;

/** Guards what Google Play forbids, and what the privacy policy promises. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PlayManifestTest {

    private final Context context = RuntimeEnvironment.getApplication();

    private List<String> requestedPermissions() throws Exception {
        return Arrays.asList(context.getPackageManager()
                .getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS)
                .requestedPermissions);
    }

    @Test
    public void doesNotInstallPackages() throws Exception {
        List<String> permissions = requestedPermissions();
        assertFalse(permissions.contains(Manifest.permission.REQUEST_INSTALL_PACKAGES));
        assertFalse(permissions.contains("android.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION"));
        assertFalse(UpdateManager.AVAILABLE);
    }

    @Test
    public void hasNoNetworkAccess() throws Exception {
        assertFalse(requestedPermissions().contains(Manifest.permission.INTERNET));
    }

    @Test
    public void keepsContactAccess() throws Exception {
        List<String> permissions = requestedPermissions();
        assertTrue(permissions.contains(Manifest.permission.READ_CONTACTS));
        assertTrue(permissions.contains(Manifest.permission.WRITE_CONTACTS));
    }

    @Test
    public void isNotBackedUp() {
        assertEquals(0, context.getApplicationInfo().flags & ApplicationInfo.FLAG_ALLOW_BACKUP);
    }
}
