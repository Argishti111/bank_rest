package com.example.bankcards.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CardNumberMaskerTest {

    @Test
    void mask_last4() {
        assertEquals("**** **** **** 1234", CardNumberMasker.mask("1234"));
    }

    @Test
    void mask_fullNumber() {
        assertEquals("**** **** **** 5678", CardNumberMasker.mask("1234567812345678"));
    }

    @Test
    void mask_withSpaces() {
        assertEquals("**** **** **** 9999", CardNumberMasker.mask("1234 5678 9012 9999"));
    }

    @Test
    void mask_null() {
        assertEquals("**** **** **** ****", CardNumberMasker.mask(null));
    }

    @Test
    void mask_empty() {
        assertEquals("**** **** **** ****", CardNumberMasker.mask(""));
    }
}
