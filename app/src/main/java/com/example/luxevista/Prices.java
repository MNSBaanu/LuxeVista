package com.example.luxevista;

import java.util.Locale;

/** Formats amounts the same way everywhere, e.g. "LKR 15,000.00". */
public final class Prices {

    private Prices() {
    }

    public static String lkr(double amount) {
        return String.format(Locale.US, "LKR %,.2f", amount);
    }
}
