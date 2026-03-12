package com.example.bankcards.util;

public final class CardNumberMasker {

    private static final String MASK = "**** **** **** ";

    private CardNumberMasker() {
    }

    public static String mask(String last4Digits) {
        if (last4Digits == null || last4Digits.isEmpty()) {
            return MASK + "****";
        }
        String last4 = last4Digits.replaceAll("\\D", "");
        if (last4.length() >= 4) {
            last4 = last4.substring(last4.length() - 4);
        } else {
            last4 = String.format("%-4s", last4).replace(' ', '*');
        }
        return MASK + last4;
    }
}
