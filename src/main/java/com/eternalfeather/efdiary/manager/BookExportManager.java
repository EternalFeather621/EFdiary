package com.eternalfeather.efdiary.manager;

import com.eternalfeather.efdiary.model.DiaryEntry;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class BookExportManager {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final DiaryManager diaryManager;

    /*
     * Minecraft 1.8.8 书本一页大概能显示 13 行左右。
     * 这里设置为 12，留一点安全空间，避免底部文字被吞。
     */
    private static final int BOOK_MAX_VISUAL_LINES = 12;

    /*
     * 估算书中一行大约能容纳多少字符。
     * 中文较宽，英文较窄。
     */
    private static final int BOOK_LINE_CHAR_LIMIT = 20;

    public BookExportManager(JavaPlugin plugin, ConfigManager configManager, DiaryManager diaryManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.diaryManager = diaryManager;
    }

    public int exportToBooks(Player player, String title) {
        List<DiaryEntry> entries = diaryManager.getEntries();

        if (entries.isEmpty()) {
            return 0;
        }

        List<String> pages = buildBookPages(entries);

        int maxPagesPerBook = configManager.getMaxPagesPerBook();

        if (maxPagesPerBook > 50) {
            maxPagesPerBook = 50;
        }

        if (maxPagesPerBook < 1) {
            maxPagesPerBook = 45;
        }

        int bookCount = 0;

        for (int start = 0; start < pages.size(); start += maxPagesPerBook) {
            int end = start + maxPagesPerBook;

            if (end > pages.size()) {
                end = pages.size();
            }

            List<String> bookPages = new ArrayList<String>();

            for (int i = start; i < end; i++) {
                bookPages.add(pages.get(i));
            }

            bookCount++;

            ItemStack book = createBook(player, title, bookPages, bookCount, pages.size(), maxPagesPerBook);

            HashMap<Integer, ItemStack> left = player.getInventory().addItem(book);

            for (ItemStack item : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), item);
            }
        }

        return bookCount;
    }

    private List<String> buildBookPages(List<DiaryEntry> entries) {
        List<String> pages = new ArrayList<String>();

        StringBuilder currentPage = new StringBuilder();
        int currentLines = 0;

        for (DiaryEntry entry : entries) {
            String entryText = buildEntryText(entry);
            int entryLines = estimateVisualLines(entryText);

            /*
             * 如果单条日记特别长，超过一页，就单独拆分。
             */
            if (entryLines > BOOK_MAX_VISUAL_LINES) {
                if (currentPage.length() > 0) {
                    pages.add(currentPage.toString());
                    currentPage = new StringBuilder();
                    currentLines = 0;
                }

                List<String> splitPages = splitLongEntry(entryText);

                for (String page : splitPages) {
                    pages.add(page);
                }

                continue;
            }

            /*
             * 如果当前页放不下完整的一条日记，就换页。
             * 如果放得下，就继续写在当前页。
             */
            if (currentLines > 0 && currentLines + entryLines > BOOK_MAX_VISUAL_LINES) {
                pages.add(currentPage.toString());
                currentPage = new StringBuilder();
                currentLines = 0;
            }

            currentPage.append(entryText);
            currentLines += entryLines;
        }

        if (currentPage.length() > 0) {
            pages.add(currentPage.toString());
        }

        if (pages.isEmpty()) {
            pages.add("全服日记暂无内容。");
        }

        return pages;
    }

    private String buildEntryText(DiaryEntry entry) {
        /*
         * 每条日记格式：
         *
         * #1 2026年5月19日 10:20:33
         * 玩家名:
         * 内容
         *
         * 注意：这里只留一个空行，不留太多空行，否则会浪费书页空间。
         */
        return "#" + entry.getId() + " " + entry.getDateText() + "\n"
                + entry.getPlayerName() + ":\n"
                + entry.getContent() + "\n\n";
    }

    /*
     * 估算文字在书中占几行。
     */
    private int estimateVisualLines(String text) {
        String[] lines = text.split("\n");

        int totalLines = 0;

        for (String line : lines) {
            if (line == null || line.length() == 0) {
                totalLines++;
                continue;
            }

            int lineCount = line.length() / BOOK_LINE_CHAR_LIMIT;

            if (line.length() % BOOK_LINE_CHAR_LIMIT != 0) {
                lineCount++;
            }

            if (lineCount <= 0) {
                lineCount = 1;
            }

            totalLines += lineCount;
        }

        return totalLines;
    }

    /*
     * 如果一条日记特别长，就把它拆成多个安全页面。
     */
    private List<String> splitLongEntry(String text) {
        List<String> result = new ArrayList<String>();

        String[] lines = text.split("\n");

        StringBuilder currentPage = new StringBuilder();
        int currentLines = 0;

        for (String line : lines) {
            List<String> wrappedLines = wrapLine(line);

            for (String wrappedLine : wrappedLines) {
                if (currentLines >= BOOK_MAX_VISUAL_LINES) {
                    result.add(currentPage.toString());
                    currentPage = new StringBuilder();
                    currentLines = 0;
                }

                currentPage.append(wrappedLine).append("\n");
                currentLines++;
            }
        }

        if (currentPage.length() > 0) {
            result.add(currentPage.toString());
        }

        return result;
    }

    private List<String> wrapLine(String line) {
        List<String> result = new ArrayList<String>();

        if (line == null || line.length() == 0) {
            result.add("");
            return result;
        }

        int index = 0;

        while (index < line.length()) {
            int end = index + BOOK_LINE_CHAR_LIMIT;

            if (end > line.length()) {
                end = line.length();
            }

            result.add(line.substring(index, end));

            index = end;
        }

        return result;
    }

    private ItemStack createBook(Player player, String title, List<String> pages, int bookIndex, int totalPageCount, int maxPagesPerBook) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);

        BookMeta meta = (BookMeta) book.getItemMeta();

        String finalTitle = title;

        int totalBooks = totalPageCount / maxPagesPerBook;

        if (totalPageCount % maxPagesPerBook != 0) {
            totalBooks++;
        }

        if (totalBooks > 1) {
            finalTitle = title + " " + bookIndex;
        }

        meta.setTitle(limitTitle(finalTitle));
        meta.setAuthor(player.getName());
        meta.setPages(pages);

        book.setItemMeta(meta);

        return book;
    }

    private String limitTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            title = configManager.getBookTitle();
        }

        if (title.length() > 32) {
            return title.substring(0, 32);
        }

        return title;
    }
}