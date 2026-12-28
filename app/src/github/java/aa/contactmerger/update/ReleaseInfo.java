package aa.contactmerger.update;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The parts of a GitHub release that the updater needs. */
public final class ReleaseInfo {

    /** End of the file name of this edition: a release also holds the APK of the store edition. */
    static final String APK_SUFFIX = "-github.apk";

    public final String tag;
    public final Version version;
    public final String notes;
    public final String apkUrl;
    public final long apkSize;

    ReleaseInfo(String tag, Version version, String notes, String apkUrl, long apkSize) {
        this.tag = tag;
        this.version = version;
        this.notes = notes;
        this.apkUrl = apkUrl;
        this.apkSize = apkSize;
    }

    /**
     * Reads the JSON answer of {@code GET /repos/{owner}/{repo}/releases/latest}.
     *
     * @return the release, or {@code null} if it is a draft, a pre-release, has no
     *         version number in its tag or has no APK of the GitHub edition.
     */
    public static ReleaseInfo fromGitHubJson(String json) throws JSONException {
        JSONObject release = new JSONObject(json);
        if (release.optBoolean("draft") || release.optBoolean("prerelease")) {
            return null;
        }
        String tag = release.optString("tag_name", "");
        Version version = Version.parse(tag);
        if (version == null) {
            return null;
        }
        JSONArray assets = release.optJSONArray("assets");
        if (assets == null) {
            return null;
        }
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.getJSONObject(i);
            String name = asset.optString("name", "");
            String url = asset.optString("browser_download_url", "");
            if (name.toLowerCase(java.util.Locale.ROOT).endsWith(APK_SUFFIX) && url.startsWith("https://")) {
                return new ReleaseInfo(tag, version, release.optString("body", ""), url,
                        asset.optLong("size", -1));
            }
        }
        return null;
    }
}
