package com.eternalfeather.efdiary.command;

import com.eternalfeather.efdiary.manager.BookExportManager;
import com.eternalfeather.efdiary.manager.ConfigManager;
import com.eternalfeather.efdiary.manager.CooldownManager;
import com.eternalfeather.efdiary.manager.DiaryManager;
import com.eternalfeather.efdiary.model.DiaryEntry;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class DiaryCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final DiaryManager diaryManager;
    private final CooldownManager cooldownManager;
    private final BookExportManager bookExportManager;

    public DiaryCommand(JavaPlugin plugin,
                        ConfigManager configManager,
                        DiaryManager diaryManager,
                        CooldownManager cooldownManager,
                        BookExportManager bookExportManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.diaryManager = diaryManager;
        this.cooldownManager = cooldownManager;
        this.bookExportManager = bookExportManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!command.getName().equalsIgnoreCase("efdiary")) {
            return false;
        }

        if (args.length == 0) {
            showPage(sender, 1);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("help")) {
            showHelp(sender);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("read")) {
            showPage(sender, 1);
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("page")) {
            int page = 1;

            if (args.length >= 2) {
                try {
                    page = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "页数必须是数字。");
                    return true;
                }
            }

            showPage(sender, page);
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("write")) {
            handleWriteCommand(sender, args);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("cancel")) {
            handleCancelCommand(sender);
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("delete")) {
            handleDeleteCommand(sender, args[1]);
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("export")) {
            handleExportCommand(sender, args);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            handleReloadCommand(sender);
            return true;
        }

        sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "未知命令。输入 /efdiary help 查看帮助。");
        return true;
    }

    private void showHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "========== EFDiary 指令帮助 ==========");
        sender.sendMessage(ChatColor.YELLOW + "/efdiary" + ChatColor.GRAY + " - 查看全服日记第一页");
        sender.sendMessage(ChatColor.YELLOW + "/efdiary read" + ChatColor.GRAY + " - 查看全服日记第一页");
        sender.sendMessage(ChatColor.YELLOW + "/efdiary page <页数>" + ChatColor.GRAY + " - 查看指定页日记");
        sender.sendMessage(ChatColor.YELLOW + "/efdiary write" + ChatColor.GRAY + " - 进入写日记模式");
        sender.sendMessage(ChatColor.YELLOW + "/efdiary write <内容>" + ChatColor.GRAY + " - 直接写入一条日记");
        sender.sendMessage(ChatColor.YELLOW + "/efdiary cancel" + ChatColor.GRAY + " - 取消写日记");

        if (sender.hasPermission("efdiary.admin")) {
            sender.sendMessage(ChatColor.YELLOW + "/efdiary delete <编号>" + ChatColor.GRAY + " - 删除指定编号的日记");
            sender.sendMessage(ChatColor.YELLOW + "/efdiary export" + ChatColor.GRAY + " - 导出全服日记为署名书");
            sender.sendMessage(ChatColor.YELLOW + "/efdiary export <书名>" + ChatColor.GRAY + " - 使用指定书名导出");
            sender.sendMessage(ChatColor.YELLOW + "/efdiary reload" + ChatColor.GRAY + " - 重载配置和日记数据");
        }

        sender.sendMessage(ChatColor.GOLD + "===================================");
    }

    private void showPage(CommandSender sender, int page) {
        if (diaryManager.isEmpty()) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.YELLOW + "全服日记目前还是空的。");
            sender.sendMessage(configManager.getPrefix() + ChatColor.GRAY + "输入 /efdiary write <内容> 写下第一条日记。");
            return;
        }

        if (page <= 0) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "页数不能小于 1。");
            return;
        }

        int pageSize = configManager.getEntriesPerPage();
        int totalPages = diaryManager.getTotalPages(pageSize);

        if (page > totalPages) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "没有这一页。当前共有 "
                    + totalPages
                    + " 页。");
            return;
        }

        List<DiaryEntry> pageEntries = diaryManager.getPageEntries(page, pageSize);

        sender.sendMessage(ChatColor.GOLD + "========== 全服日记 第 "
                + ChatColor.YELLOW + page
                + ChatColor.GOLD + " / "
                + ChatColor.YELLOW + totalPages
                + ChatColor.GOLD + " 页 ==========");

        for (DiaryEntry entry : pageEntries) {
            sender.sendMessage(ChatColor.GRAY + "#"
                    + entry.getId()
                    + " "
                    + ChatColor.YELLOW
                    + entry.getDateText()
                    + ChatColor.GRAY
                    + " - "
                    + ChatColor.WHITE
                    + entry.getPlayerName()
                    + ChatColor.GRAY
                    + "："
                    + ChatColor.WHITE
                    + entry.getContent());
        }

        sendPageButtons(sender, page, totalPages);

        sender.sendMessage(ChatColor.GOLD + "===================================");
    }

    private void sendPageButtons(CommandSender sender, int page, int totalPages) {
        if (!(sender instanceof Player)) {
            if (page > 1) {
                sender.sendMessage(ChatColor.GRAY + "上一页：/efdiary page " + (page - 1));
            }

            if (page < totalPages) {
                sender.sendMessage(ChatColor.GRAY + "下一页：/efdiary page " + (page + 1));
            }

            return;
        }

        Player player = (Player) sender;

        if (totalPages <= 1) {
            player.sendMessage(ChatColor.DARK_GRAY + "[上一页] " + ChatColor.DARK_GRAY + "[下一页]");
            return;
        }

        StringBuilder json = new StringBuilder();

        json.append("[\"\"");

        if (page > 1) {
            json.append(",")
                    .append("{")
                    .append("\"text\":\"[上一页]\",")
                    .append("\"color\":\"yellow\",")
                    .append("\"clickEvent\":{")
                    .append("\"action\":\"run_command\",")
                    .append("\"value\":\"/efdiary page ").append(page - 1).append("\"")
                    .append("},")
                    .append("\"hoverEvent\":{")
                    .append("\"action\":\"show_text\",")
                    .append("\"value\":\"点击查看第 ").append(page - 1).append(" 页\"")
                    .append("}")
                    .append("}");
        } else {
            json.append(",")
                    .append("{")
                    .append("\"text\":\"[上一页]\",")
                    .append("\"color\":\"dark_gray\"")
                    .append("}");
        }

        json.append(",")
                .append("{")
                .append("\"text\":\"  \",")
                .append("\"color\":\"gray\"")
                .append("}");

        if (page < totalPages) {
            json.append(",")
                    .append("{")
                    .append("\"text\":\"[下一页]\",")
                    .append("\"color\":\"yellow\",")
                    .append("\"clickEvent\":{")
                    .append("\"action\":\"run_command\",")
                    .append("\"value\":\"/efdiary page ").append(page + 1).append("\"")
                    .append("},")
                    .append("\"hoverEvent\":{")
                    .append("\"action\":\"show_text\",")
                    .append("\"value\":\"点击查看第 ").append(page + 1).append(" 页\"")
                    .append("}")
                    .append("}");
        } else {
            json.append(",")
                    .append("{")
                    .append("\"text\":\"[下一页]\",")
                    .append("\"color\":\"dark_gray\"")
                    .append("}");
        }

        json.append("]");

        Bukkit.dispatchCommand(
                Bukkit.getConsoleSender(),
                "tellraw " + player.getName() + " " + json.toString()
        );
    }

    private void handleWriteCommand(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "只有玩家可以写日记。");
            return;
        }

        Player player = (Player) sender;

        if (args.length == 1) {
            long remaining = cooldownManager.getRemainingSeconds(
                    player.getUniqueId(),
                    configManager.getWriteCooldownSeconds()
            );

            if (!player.hasPermission("efdiary.admin") && remaining > 0) {
                player.sendMessage(configManager.getPrefix() + ChatColor.RED + "你写日记太频繁了，请 "
                        + remaining
                        + " 秒后再试。");
                return;
            }

            diaryManager.startWriting(player.getUniqueId());

            player.sendMessage(configManager.getPrefix() + ChatColor.YELLOW + "请在聊天框输入你要写入全服日记的内容。");
            player.sendMessage(configManager.getPrefix() + ChatColor.GRAY + "输入 cancel 可以取消。");
            player.sendMessage(configManager.getPrefix() + ChatColor.GRAY + "字数限制："
                    + configManager.getMaxMessageLength()
                    + " 字。");
            return;
        }

        String content = joinArgs(args, 1);
        writeDiaryDirectly(player, content);
    }

    private void writeDiaryDirectly(Player player, String content) {
        content = content.trim();

        if (content.isEmpty()) {
            player.sendMessage(configManager.getPrefix() + ChatColor.RED + "日记内容不能为空。");
            return;
        }

        if (content.length() > configManager.getMaxMessageLength()) {
            player.sendMessage(configManager.getPrefix() + ChatColor.RED + "日记内容太长，最多只能输入 "
                    + configManager.getMaxMessageLength()
                    + " 个字。");
            return;
        }

        if (!player.hasPermission("efdiary.admin")) {
            long remaining = cooldownManager.getRemainingSeconds(
                    player.getUniqueId(),
                    configManager.getWriteCooldownSeconds()
            );

            if (remaining > 0) {
                player.sendMessage(configManager.getPrefix() + ChatColor.RED + "你写日记太频繁了，请 "
                        + remaining
                        + " 秒后再试。");
                return;
            }
        }

        diaryManager.addEntry(player, content);
        cooldownManager.markWrite(player.getUniqueId());

        player.sendMessage(configManager.getPrefix() + ChatColor.GREEN + "你的日记已写入全服日记。");
    }

    private void handleCancelCommand(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "只有玩家可以取消写日记。");
            return;
        }

        Player player = (Player) sender;

        if (!diaryManager.isWriting(player.getUniqueId())) {
            player.sendMessage(configManager.getPrefix() + ChatColor.YELLOW + "你当前没有正在写日记。");
            return;
        }

        diaryManager.cancelWriting(player.getUniqueId());
        player.sendMessage(configManager.getPrefix() + ChatColor.GREEN + "已取消写日记。");
    }

    private void handleDeleteCommand(CommandSender sender, String idText) {
        if (!sender.hasPermission("efdiary.admin")) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "你没有权限使用这个命令。");
            return;
        }

        int id;

        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "编号必须是数字。");
            return;
        }

        boolean success = diaryManager.deleteEntry(id);

        if (success) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.GREEN + "已删除编号为 #"
                    + id
                    + " 的日记。");
        } else {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "没有找到编号为 #"
                    + id
                    + " 的日记。");
        }
    }

    private void handleExportCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("efdiary.admin")) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "你没有权限使用这个命令。");
            return;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "只有玩家可以获得导出的书。");
            return;
        }

        Player player = (Player) sender;

        String title = configManager.getBookTitle();

        if (args.length >= 2) {
            title = joinArgs(args, 1);
        }

        int count = bookExportManager.exportToBooks(player, title);

        if (count <= 0) {
            player.sendMessage(configManager.getPrefix() + ChatColor.YELLOW + "全服日记目前是空的，无法导出。");
            return;
        }

        player.sendMessage(configManager.getPrefix() + ChatColor.GREEN + "已导出全服日记，共生成 "
                + count
                + " 本署名书。");
    }

    private void handleReloadCommand(CommandSender sender) {
        if (!sender.hasPermission("efdiary.admin")) {
            sender.sendMessage(configManager.getPrefix() + ChatColor.RED + "你没有权限使用这个命令。");
            return;
        }

        configManager.loadConfig();
        diaryManager.loadDiary();

        sender.sendMessage(configManager.getPrefix() + ChatColor.GREEN + "配置和日记数据已重新加载。");
    }

    private String joinArgs(String[] args, int startIndex) {
        StringBuilder builder = new StringBuilder();

        for (int i = startIndex; i < args.length; i++) {
            if (builder.length() > 0) {
                builder.append(" ");
            }

            builder.append(args[i]);
        }

        return builder.toString();
    }
}