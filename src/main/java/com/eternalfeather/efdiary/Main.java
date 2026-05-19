package com.eternalfeather.efdiary;

import com.eternalfeather.efdiary.command.DiaryCommand;
import com.eternalfeather.efdiary.listener.DiaryChatListener;
import com.eternalfeather.efdiary.manager.BookExportManager;
import com.eternalfeather.efdiary.manager.ConfigManager;
import com.eternalfeather.efdiary.manager.CooldownManager;
import com.eternalfeather.efdiary.manager.DiaryManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private ConfigManager configManager;
    private DiaryManager diaryManager;
    private CooldownManager cooldownManager;
    private BookExportManager bookExportManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        diaryManager = new DiaryManager(this);
        cooldownManager = new CooldownManager();
        bookExportManager = new BookExportManager(this, configManager, diaryManager);

        configManager.loadConfig();
        diaryManager.loadDiary();

        Bukkit.getPluginManager().registerEvents(
                new DiaryChatListener(this, configManager, diaryManager, cooldownManager),
                this
        );

        getCommand("efdiary").setExecutor(
                new DiaryCommand(this, configManager, diaryManager, cooldownManager, bookExportManager)
        );

        getLogger().info("EFDiary enabled!");
    }

    @Override
    public void onDisable() {
        if (diaryManager != null) {
            diaryManager.saveDiary();
        }

        getLogger().info("EFDiary disabled!");
    }
}