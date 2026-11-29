package com.ollieapps.collegeplanner;

import static org.junit.Assert.assertEquals;

import com.ollieapps.collegeplanner.Backend.Date;
import org.junit.Test;

public class DateTest {
    @Test
    public void formatDueDateForDisplay_handlesIsoAndLegacyFormats() {
        assertEquals("28-11-2026", Date.formatDueDateForDisplay("2026-11-28"));
        assertEquals("5-9-2014", Date.formatDueDateForDisplay("2014-9-5"));
        assertEquals("", Date.formatDueDateForDisplay(null));
        assertEquals("", Date.formatDueDateForDisplay("   "));
        assertEquals("invalid", Date.formatDueDateForDisplay("invalid"));
    }
}
