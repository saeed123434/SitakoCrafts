package com.sitakocrafts.util;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public final class TextUtil {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacyAmpersand();
    private static final PlainTextComponentSerializer PLAIN_SERIALIZER = PlainTextComponentSerializer.plainText();
    public static final String DIVIDER = "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>";
    public static final String SHORT_DIVIDER = "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>";
    public static final String GRADIENT_GOLD = "<gradient:#FFD700:#FFAA00>";
    public static final String GRADIENT_ORANGE = "<gradient:#FFAA00:#FF5500>";
    public static final String GRADIENT_GREEN = "<gradient:#55FF55:#00AA00>";
    public static final String GRADIENT_CYAN = "<gradient:#55FFFF:#00AAAA>";
    public static final String GRADIENT_RED = "<gradient:#FF5555:#FF0055>";
    public static final String GRADIENT_PURPLE = "<gradient:#D946EF:#8B5CF6>";

    private TextUtil() {
    }

    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        if (input.contains("&") && !input.contains("<")) {
            return LEGACY_SERIALIZER.deserialize(input).decoration(TextDecoration.ITALIC, false);
        }
        return MINI_MESSAGE.deserialize(input).decoration(TextDecoration.ITALIC, false);
    }

    public static List<Component> parseList(List<String> lines) {
        ArrayList<Component> components = new ArrayList<Component>();
        if (lines == null) {
            return components;
        }
        for (String line : lines) {
            components.add(TextUtil.parse(line));
        }
        return components;
    }

    public static String toPlainText(Component component) {
        if (component == null) {
            return "";
        }
        return PLAIN_SERIALIZER.serialize(component);
    }

    public static String toMiniMessage(Component component) {
        if (component == null) {
            return "";
        }
        return (String)MINI_MESSAGE.serialize(component);
    }

    public static Component itemName(String text) {
        return TextUtil.parse(text).decoration(TextDecoration.ITALIC, false);
    }

    public static Component guiBorder() {
        return Component.text((String)" ").decoration(TextDecoration.ITALIC, false);
    }
}

