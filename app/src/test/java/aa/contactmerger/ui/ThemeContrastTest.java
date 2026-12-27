package aa.contactmerger.ui;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Color;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CursorAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.lang.reflect.Field;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import aa.contactmerger.LogActivity;
import aa.contactmerger.R;
import aa.contactmerger.log.Database;

/**
 * Les textes des deux listes doivent rester lisibles sur le fond des lignes,
 * en thème clair comme en thème sombre.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ThemeContrastTest {

    private static final int[] ROW_COLORS = {
            R.color.surface_background, R.color.row_background_a, R.color.row_background_b
    };

    /** La base est statique : celle d'un test précédent n'est plus utilisable. */
    @Before
    public void resetDatabase() throws ReflectiveOperationException {
        Field db = Database.class.getDeclaredField("db");
        db.setAccessible(true);
        db.set(null, null);
    }

    @Test
    @Config(qualifiers = "notnight")
    public void mergeRowIsReadableInLightTheme() {
        checkMergeRowText();
    }

    @Test
    @Config(qualifiers = "night")
    public void mergeRowIsReadableInDarkTheme() {
        View row = checkMergeRowText();
        assertReadable(row.getContext(), textColor(row, R.id.accept), 3.0);
        assertReadable(row.getContext(), textColor(row, R.id.add), 3.0);
        assertReadable(row.getContext(), textColor(row, R.id.remove), 3.0);
    }

    @Test
    @Config(qualifiers = "notnight")
    public void logRowIsReadableInLightTheme() {
        checkLogRowText();
    }

    @Test
    @Config(qualifiers = "night")
    public void logRowIsReadableInDarkTheme() {
        checkLogRowText();
    }

    @Test
    public void rowColorsFollowSystemTheme() {
        for (int color : ROW_COLORS) {
            RuntimeEnvironment.setQualifiers("notnight");
            int light = RuntimeEnvironment.getApplication().getColor(color);
            RuntimeEnvironment.setQualifiers("night");
            int dark = RuntimeEnvironment.getApplication().getColor(color);
            assertNotEquals(light, dark);
        }
    }

    private static View checkMergeRowText() {
        Context context = new ContextThemeWrapper(
                RuntimeEnvironment.getApplication(), R.style.AppTheme);
        View row = LayoutInflater.from(context).inflate(R.layout.merge_list_item, null);
        assertReadable(context, textColor(row, R.id.contactname), 4.5);
        assertReadable(context, textColor(row, R.id.contactdetails), 4.5);
        return row;
    }

    /** Passe par LogActivity : la ligne doit être créée avec le thème de l'activité. */
    private static void checkLogRowText() {
        LogActivity activity = Robolectric.buildActivity(LogActivity.class).create().get();
        ListView list = activity.findViewById(R.id.action_list);
        View row = ((CursorAdapter) list.getAdapter()).newView(activity, null, list);
        assertReadable(activity, textColor(row, R.id.actiontext), 4.5);
    }

    private static int textColor(View row, int id) {
        return ((TextView) row.findViewById(id)).getCurrentTextColor();
    }

    private static void assertReadable(Context context, int text, double minimum) {
        for (int id : ROW_COLORS) {
            int background = context.getColor(id);
            double ratio = contrast(text, background);
            assertTrue(String.format("Contraste %.2f < %.1f : texte #%08X sur #%08X",
                    ratio, minimum, text, background), ratio >= minimum);
        }
    }

    /** Rapport de contraste WCAG, transparence du texte comprise. */
    private static double contrast(int text, int background) {
        float alpha = Color.alpha(text) / 255f;
        int blended = Color.rgb(
                Math.round(Color.red(text) * alpha + Color.red(background) * (1 - alpha)),
                Math.round(Color.green(text) * alpha + Color.green(background) * (1 - alpha)),
                Math.round(Color.blue(text) * alpha + Color.blue(background) * (1 - alpha)));
        double a = Color.luminance(blended);
        double b = Color.luminance(background);
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }
}
