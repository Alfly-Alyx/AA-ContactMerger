package com.alyx.contactmerger.update;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Numeric version extracted from a version name or a Git tag.
 *
 * <p>The first group of dot-separated numbers is used, so "AA-1.0", "v1.0" and
 * "AA-ContactMerger-1.0" are all read as 1.0. Missing components count as zero
 * (1.0 equals 1.0.0).</p>
 */
public final class Version implements Comparable<Version> {

    private static final Pattern NUMBERS = Pattern.compile("\\d+(?:\\.\\d+)*");

    private final int[] parts;

    private Version(int[] parts) {
        this.parts = parts;
    }

    /** Returns the version found in {@code text}, or {@code null} if it holds no number. */
    public static Version parse(String text) {
        if (text == null) {
            return null;
        }
        Matcher matcher = NUMBERS.matcher(text);
        if (!matcher.find()) {
            return null;
        }
        String[] tokens = matcher.group().split("\\.");
        List<Integer> values = new ArrayList<>();
        for (String token : tokens) {
            try {
                values.add(Integer.parseInt(token));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        int[] parts = new int[values.size()];
        for (int i = 0; i < parts.length; i++) {
            parts[i] = values.get(i);
        }
        return new Version(parts);
    }

    @Override
    public int compareTo(Version other) {
        int length = Math.max(parts.length, other.parts.length);
        for (int i = 0; i < length; i++) {
            int a = i < parts.length ? parts[i] : 0;
            int b = i < other.parts.length ? other.parts[i] : 0;
            if (a != b) {
                return a < b ? -1 : 1;
            }
        }
        return 0;
    }

    public boolean isNewerThan(Version other) {
        return other == null || compareTo(other) > 0;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Version && compareTo((Version) o) == 0;
    }

    @Override
    public int hashCode() {
        int length = parts.length;
        while (length > 0 && parts[length - 1] == 0) {
            length--;
        }
        int hash = 1;
        for (int i = 0; i < length; i++) {
            hash = 31 * hash + parts[i];
        }
        return hash;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append('.');
            }
            sb.append(parts[i]);
        }
        return sb.toString();
    }
}
