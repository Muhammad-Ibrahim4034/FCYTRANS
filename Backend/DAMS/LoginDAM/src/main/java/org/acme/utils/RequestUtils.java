
package org.acme.utils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class RequestUtils {

    // Prevent object creation
    private RequestUtils() {
    }

    // =========================================
    // NULL AND EMPTY VALIDATION
    // =========================================

    public static boolean isNull(Object value) {
        return value == null;
    }

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // =========================================
    // GENERIC REQUIRED FIELD VALIDATION
    // =========================================

    /**
     * Validates multiple required parameters.
     * Supports any number of parameters.
     */
    public static boolean areRequired(Object... values) {

        if (values == null) {
            return false;
        }

        for (Object value : values) {

            if (value == null) {
                return false;
            }

            if (value instanceof String &&
                    ((String) value).trim().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns the first missing field name.
     * Returns null if all fields are valid.
     */
    public static String getMissingField(
            Map<String, String> fields) {

        if (fields == null) {
            return "Invalid Request";
        }

        for (Map.Entry<String, String> field : fields.entrySet()) {

            if (isEmpty(field.getValue())) {
                return field.getKey() + " is required";
            }
        }

        return null;
    }

    // =========================================
    // STRING NORMALIZATION
    // =========================================

    public static String trim(String value) {

        return value == null ? null : value.trim();
    }

    public static String normalizeUpperCase(String value) {

        return value == null
                ? null
                : value.trim().toUpperCase();
    }

    public static String normalizeLowerCase(String value) {

        return value == null
                ? null
                : value.trim().toLowerCase();
    }

    // =========================================
    // REGEX VALIDATION
    // =========================================

    public static boolean matches(
            String value,
            String regex) {

        if (isEmpty(value) || isEmpty(regex)) {
            return false;
        }

        return value.trim().matches(regex);
    }

    // =========================================
    // ACCOUNT NUMBER VALIDATION
    // =========================================

    /**
     * Expected format:
     * XXXX-XXXX-XXXXXX-XX-X
     */
    public static boolean isValidAccountNumber(
            String accountNumber) {

        String regex = "^\\d{4}-\\d{4}-\\d{6}-\\d{2}-\\d$";

        return matches(accountNumber, regex);
    }

    /**
     * Expected IBAN format:
     * PKXXBBBBXXXXXXXXXXXXXXXX
     */
    public static boolean isValidIBAN(String iban) {

        String regex = "^PK\\d{2}[A-Z]{4}\\d{16}$";

        return matches(normalizeUpperCase(iban), regex);
    }

    // =========================================
    // ACCOUNT NUMBER SPLITTING
    // =========================================

    /**
     * Splits account number into its components.
     */
    public static String[] splitAccountNumber(
            String accountNumber) {

        if (!isValidAccountNumber(accountNumber)) {
            return new String[0];
        }

        return accountNumber.trim().split("-");
    }

    /**
     * Returns account number components with names.
     */
    public static Map<String, String> getAccountNumberParts(
            String accountNumber) {

        Map<String, String> parts = new LinkedHashMap<>();

        String[] values = splitAccountNumber(accountNumber);

        if (values.length != 5) {
            return parts;
        }

        parts.put("branchCode", values[0]);
        parts.put("accountTypeId", values[1]);
        parts.put("customerNo", values[2]);
        parts.put("runNo", values[3]);
        parts.put("checkDigit", values[4]);

        return parts;
    }

    // =========================================
    // GENERIC STRING SPLITTING
    // =========================================

    public static String[] split(
            String value,
            String delimiter) {

        if (isEmpty(value) || isEmpty(delimiter)) {
            return new String[0];
        }

        return value.trim().split(
                Pattern.quote(delimiter)
        );
    }

    // =========================================
    // MAP VALIDATION
    // =========================================

    public static boolean isMapEmpty(Map<?, ?> map) {

        return map == null || map.isEmpty();
    }
}
