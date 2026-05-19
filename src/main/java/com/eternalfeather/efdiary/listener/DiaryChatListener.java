package com.eternalfeather.efdiary.listener;

import com.eternalfeather.efdiary.manager.ConfigManager;
import com.eternalfeather.efdiary.manager.CooldownManager;
import com.eternalfeather.efdiary.manager.DiaryManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class DiaryChatListener implements Listener {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final DiaryManager diaryManager;
    private final CooldownManager cooldownManager;

    public DiaryChatListener(JavaPlugin plugin,
                             ConfigManager configManager,
                             DiaryManager diaryManager,
                             CooldownManager cooldownManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.diaryManager = diaryManager;
        this.cooldownManager = cooldownManager;
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        final Player player = event.getPlayer();

        if (!diaryManager.isWriting(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);

        final String message = event.getMessage();

        Bukkit.getScheduler().runTask(plugin, new Runnable() {
            @Override
            public void run() {
                handleDiaryInput(player, message);
            }
        });
    }

    private void handleDiaryInput(Player player, String message) {
        if (!diaryManager.isWriting(player.getUniqueId())) {
            return;
        }

        String content = message.trim();

        if (content.equalsIgnoreCase("cancel")) {
            diaryManager.cancelWriting(player.getUniqueId());
            player.sendMessage(configManager.getPrefix() + ChatColor.YELLOW + "已取消写入日记。");
            return;
        }

        if (content.isEmpty()) {
            player.sendMessage(configManager.getPrefix() + ChatColor.RED + "日记内容不能为空，请重新输入。输入 cancel 可以取消。");
            return;
        }

        if (content.length() > configManager.getMaxMessageLength()) {
            player.sendMessage(configManager.getPrefix() + ChatColor.RED + "日记内容太长，最多只能输入 "
                    + configManager.getMaxMessageLength()
                    + " 个字。请重新输入。");
            return;
        }

        if (!player.hasPermission("efdiary.admin")) {
            long remaining = cooldownManager.getRemainingSeconds(
                    player.getUniqueId(),
                    configManager.getWriteCooldownSeconds()
            );

            if (remaining > 0) {
                diaryManager.cancelWriting(player.getUniqueId());
                player.sendMessage(configManager.getPrefix() + ChatColor.RED + "你写日记太频繁了，请 "
                        + remaining
                        + " 秒后再试。");
                return;
            }
        }

        diaryManager.addEntry(player, content);
        cooldownManager.markWrite(player.getUniqueId());
        diaryManager.cancelWriting(player.getUniqueId());

        player.sendMessage(configManager.getPrefix() + ChatColor.GREEN + "你的日记已写入全服日记。");
    }
}