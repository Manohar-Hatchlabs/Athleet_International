package com.athleet.academy.common;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Writes CSV that is safe to open in a spreadsheet. Text from users goes through {@link #text}; numbers are written as
 * they are, so a negative number stays a number.
 */
public final class Csv {

    /** A spreadsheet runs a text cell starting with one of these as a formula. */
    private static final String FORMULA_STARTS = "=+-@\t\r";

    private final StringBuilder out = new StringBuilder("﻿");

    /** A text value that a spreadsheet will not run as a formula; empty for null. */
    public static String text(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return FORMULA_STARTS.indexOf(value.charAt(0)) >= 0 ? "'" + value : value;
    }

    /** Takes off the quote that {@link #text} added, so that a downloaded file can be uploaded again. */
    public static String unguard(String value) {
        return value.length() > 1 && value.charAt(0) == '\'' && FORMULA_STARTS.indexOf(value.charAt(1)) >= 0
                ? value.substring(1) : value;
    }

    public Csv line(List<String> values) {
        for (int i = 0; i < values.size(); i++) {
            String v = values.get(i);
            if (i > 0) {
                out.append(',');
            }
            if (v.indexOf(',') >= 0 || v.indexOf('"') >= 0 || v.indexOf('\n') >= 0 || v.indexOf('\r') >= 0) {
                out.append('"').append(v.replace("\"", "\"\"")).append('"');
            } else {
                out.append(v);
            }
        }
        out.append("\r\n");
        return this;
    }

    /** UTF-8 with a byte order mark, so Excel reads it correctly. */
    public byte[] bytes() {
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }
}
