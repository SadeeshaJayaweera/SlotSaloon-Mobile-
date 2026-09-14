package com.slotsaloon.mobile.ui;

import static org.junit.Assert.*;
import org.junit.Test;
import com.slotsaloon.mobile.ui.util.CurrencyFormatter;

public class CurrencyFormatterTest {
    @Test
    public void testLkrFormatting() {
        assertEquals("LKR 4,500.00", CurrencyFormatter.formatLkr(4500.0));
        assertEquals("LKR 50.00", CurrencyFormatter.formatLkr(50.0));
    }
}
