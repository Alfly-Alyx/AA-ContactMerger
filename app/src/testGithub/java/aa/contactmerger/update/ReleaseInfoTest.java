package aa.contactmerger.update;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ReleaseInfoTest {

    private static String release(String tag, boolean prerelease, String assets) {
        return "{\"tag_name\":\"" + tag + "\",\"draft\":false,\"prerelease\":" + prerelease
                + ",\"body\":\"Notes\",\"assets\":[" + assets + "]}";
    }

    private static String asset(String name, long size) {
        return "{\"name\":\"" + name + "\",\"size\":" + size
                + ",\"browser_download_url\":\"https://github.com/o/r/releases/download/t/" + name + "\"}";
    }

    @Test
    public void picksTheApkAsset() throws Exception {
        ReleaseInfo info = ReleaseInfo.fromGitHubJson(release("v1.1", false,
                asset("AA-ContactMerger-1.1-store.apk", 4100000) + ","
                        + asset("AA-ContactMerger-1.1-github.apk", 4200000)));
        assertNotNull(info);
        assertEquals("v1.1", info.tag);
        assertEquals(Version.parse("1.1"), info.version);
        assertEquals("Notes", info.notes);
        assertEquals(4200000, info.apkSize);
        assertEquals("https://github.com/o/r/releases/download/t/AA-ContactMerger-1.1-github.apk", info.apkUrl);
    }

    @Test
    public void ignoresTheStoreEdition() throws Exception {
        assertNull(ReleaseInfo.fromGitHubJson(release("v1.1", false,
                asset("AA-ContactMerger-1.1-store.apk", 10))));
    }

    @Test
    public void ignoresReleasesWithoutApk() throws Exception {
        assertNull(ReleaseInfo.fromGitHubJson(release("v1.1", false, asset("notes.txt", 10))));
    }

    @Test
    public void ignoresPrereleases() throws Exception {
        assertNull(ReleaseInfo.fromGitHubJson(release("v1.1", true, asset("app-github.apk", 10))));
    }

    @Test
    public void ignoresTagsWithoutVersion() throws Exception {
        assertNull(ReleaseInfo.fromGitHubJson(release("latest", false, asset("app-github.apk", 10))));
    }
}
