package com.eternalfeather.efdiary.manager;

import com.eternalfeather.efdiary.util.ColorUtil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigManager {

    private final JavaPlugin plugin;

    private String prefix;
    private int writeCooldownSeconds;
    private int maxMessageLength;
    private int entriesPerPage;

    private String bookTitle;
    private int bookPageCharLimit;
    private int maxPagesPerBook;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        plugin.reloadConfig();

        FileConfiguration config = plugin.getConfig();

        prefix = ColorUtil.color(config.getString("settings.prefix", "&6[全服日记]&r "));
        writeCooldownSeconds = config.getInt("settings.write-cooldown-seconds", 120);
        maxMessageLength = config.getInt("settings.max-message-length", 50);
        entriesPerPage = config.getInt("settings.entries-per-page", 8);

        bookTitle = config.getString("book.title", "全服日记");
        bookPageCharLimit = config.getInt("book.page-char-limit", 220);
        maxPagesPerBook = config.getInt("book.max-pages-per-book", 45);

        if (writeCooldownSeconds < 0) {
            writeCooldownSeconds = 0;
        }

        if (maxMessageLength < 1) {
            maxMessageLength = 50;
        }

        if (entriesPerPage < 1) {
            entriesPerPage = 8;
        }

        if (bookPageCharLimit < 50) {
            bookPageCharLimit = 220;
        }

        if (maxPagesPerBook < 1) {
            maxPagesPerBook = 45;
        }
    }

    public String getPrefix() {
        return prefix;
    }

    public int getWriteCooldownSeconds() {
        return writeCooldownSeconds;
    }

    public int getMaxMessageLength() {
        return maxMessageLength;
    }

    public int getEntriesPerPage() {
        return entriesPerPage;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public int getBookPageCharLimit() {
        return bookPageCharLimit;
    }

    public int getMaxPagesPerBook() {
        return maxPagesPerBook;
    }
}