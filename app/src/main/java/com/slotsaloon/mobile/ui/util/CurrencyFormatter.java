package com.slotsaloon.mobile.ui.util;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyFormatter {
    public static String formatLkr(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "LKR " + nf.format(amount);
    }
}
