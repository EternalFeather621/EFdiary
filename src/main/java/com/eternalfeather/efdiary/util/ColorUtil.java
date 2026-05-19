package com.eternalfeather.efdiary.util;

import org.bukkit.ChatColor;

public class ColorUtil {

    private ColorUtil() {
    }

    public static String color(String text) {
        if (text == null) {
            return "";
        }

        return ChatColor.translateAlternateColorCodes('&', text);
    }
}