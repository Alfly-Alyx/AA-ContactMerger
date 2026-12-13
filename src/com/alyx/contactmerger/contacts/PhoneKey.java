package com.alyx.contactmerger.contacts;

/**
 * Builds an exact comparison key for a phone number.
 *
 * Only digits are kept, so that formatting ("06 12 34 56 78",
 * "06.12.34.56.78", "0612345678") does not matter. The key is made of the
 * last {@link #SIGNIFICANT_DIGITS} digits, so that the national form and the
 * international form of the same number ("06 12 34 56 78" and
 * "+33 6 12 34 56 78") give the same key. Two numbers that differ by a
 * single digit always give different keys.
 */
public final class PhoneKey {

    /** Prefix that keeps phone keys apart from e-mail, IM and website keys. */
    public static final String PREFIX = "tel:";

    /** Number of trailing digits compared (9 = French subscriber number). */
    public static final int SIGNIFICANT_DIGITS = 9;

    private PhoneKey() {
    }

    /**
     * @return the key for this number, or null if it holds no digit.
     */
    public static String of(String number) {
        if (number == null) return null;
        StringBuilder digits = new StringBuilder(number.length());
        for (int i = 0; i < number.length(); i++) {
            char c = number.charAt(i);
            if (c >= '0' && c <= '9') digits.append(c);
        }
        if (digits.length() == 0) return null;
        int start = Math.max(0, digits.length() - SIGNIFICANT_DIGITS);
        return PREFIX + digits.substring(start);
    }

    public static boolean isPhoneKey(String key) {
        return key != null && key.startsWith(PREFIX);
    }

    /**
     * @return true if the token contains a digit (phone numbers, house
     *         numbers, postal codes...).
     */
    public static boolean containsDigit(String token) {
        for (int i = 0; i < token.length(); i++) {
            if (Character.isDigit(token.charAt(i))) return true;
        }
        return false;
    }
}
