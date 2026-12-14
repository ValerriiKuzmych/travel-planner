package io.github.valeriikuzmych.travelplanner.util;

import java.util.Locale;

public class EmailUtils {


    private EmailUtils() {
    }

    public static String normalize(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

}

