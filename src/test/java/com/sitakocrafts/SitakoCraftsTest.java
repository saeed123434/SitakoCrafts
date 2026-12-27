package com.sitakocrafts;

import com.sitakocrafts.util.TextUtil;
import com.sitakocrafts.util.TimeUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SitakoCraftsTest {

    @Test
    void testTimeFormattingAndParsing() {
        assertEquals(0L, TimeUtil.parseDurationMs("0s"));
        assertEquals(65_000L, TimeUtil.parseDurationMs("1m 5s"));
        assertEquals(3_661_000L, TimeUtil.parseDurationMs("1h 1m 1s"));
        assertFalse(TimeUtil.formatShort(125_000L).isEmpty());
    }

    @Test
    void testTextParsing() {
        Component c = TextUtil.parse("<gradient:#00FF5A:#FFD700><bold>SitakoCrafts</bold></gradient>");
        assertEquals("SitakoCrafts", PlainTextComponentSerializer.plainText().serialize(c));
    }
}
