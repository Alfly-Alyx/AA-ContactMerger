package com.alyx.contactmerger.update;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VersionTest {

    @Test
    public void readsNumbersFromVersionNamesAndTags() {
        assertEquals("1.0", Version.parse("AA-1.0").toString());
        assertEquals("1.0", Version.parse("AA-ContactMerger-1.0").toString());
        assertEquals("1.2.3", Version.parse("v1.2.3").toString());
        assertEquals("1.0", Version.parse("1.0_beta").toString());
    }

    @Test
    public void returnsNullWithoutNumber() {
        assertNull(Version.parse(null));
        assertNull(Version.parse("latest"));
    }

    @Test
    public void comparesComponentByComponent() {
        assertTrue(Version.parse("v1.1").isNewerThan(Version.parse("AA-1.0")));
        assertTrue(Version.parse("v1.10").isNewerThan(Version.parse("AA-1.9")));
        assertTrue(Version.parse("v2.0").isNewerThan(Version.parse("AA-1.99.9")));
        assertTrue(Version.parse("v1.0.1").isNewerThan(Version.parse("AA-1.0")));
        assertFalse(Version.parse("AA-ContactMerger-1.0").isNewerThan(Version.parse("AA-1.0")));
        assertFalse(Version.parse("v0.9").isNewerThan(Version.parse("AA-1.0")));
    }

    @Test
    public void missingComponentsCountAsZero() {
        assertEquals(Version.parse("1.0"), Version.parse("1.0.0"));
        assertEquals(Version.parse("1.0").hashCode(), Version.parse("1.0.0").hashCode());
    }

    @Test
    public void anyVersionIsNewerThanUnknown() {
        assertTrue(Version.parse("1.0").isNewerThan(null));
    }
}
