package com.library.search;

import java.util.Locale;

public final class Isbns {

    private Isbns() {
    }

    /** "978-0-13-468599-1" -> "9780134685991"; a trailing check digit "x" becomes "X". */
    public static String normalize(String isbn) {
        return isbn.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }
}
