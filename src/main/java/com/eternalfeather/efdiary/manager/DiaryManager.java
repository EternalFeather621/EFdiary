package com.eternalfeather.efdiary.manager;

import com.eternalfeather.efdiary.model.DiaryEntry;
import com.eternalfeather.efdiary.util.TimeUtil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class DiaryManager {

    private final JavaPlugin plugin;

    private File diaryFile;
    private FileConfiguration diaryConfig;

    private int nextId = 1;

    private final List<DiaryEntry> entries = new ArrayList<DiaryEntry>();
    private final Set<UUID> waitingPlayers = new HashSet<UUID>();

    public DiaryManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadDiary() {
        diaryFile = new File(plugin.getDataFolder(), "diary.yml");

        if (!diaryFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                diaryFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("无法创建 diary.yml");
                e.printStackTrace();
                return;
            }
        }

        diaryConfig = YamlConfiguration.loadConfiguration(diaryFile);

        nextId = diaryConfig.getInt("next-id", 1);

        entries.clear();

        List<Map<?, ?>> mapList = diaryConfig.getMapList("entries");

        for (Map<?, ?> map : mapList) {
            try {
                int id = Integer.parseInt(String.valueOf(map.get("id")));
                UUID uuid = UUID.fromString(String.valueOf(map.get("uuid")));
                String name = String.valueOf(map.get("name"));
                String date = String.valueOf(map.get("date"));
                String content = String.valueOf(map.get("content"));

                entries.add(new DiaryEntry(id, uuid, name, date, content));
            } catch (Exception ignored) {
            }
        }

        plugin.getLogger().info("Loaded " + entries.size() + " diary entries.");
    }

    public void saveDiary() {
        if (diaryConfig == null || diaryFile == null) {
            return;
        }

        diaryConfig.set("next-id", nextId);

        List<Map<String, Object>> mapList = new ArrayList<Map<String, Object>>();

        for (DiaryEntry entry : entries) {
            Map<String, Object> map = new LinkedHashMap<String, Object>();

            map.put("id", entry.getId());
            map.put("uuid", entry.getUuid().toString());
            map.put("name", entry.getPlayerName());
            map.put("date", entry.getDateText());
            map.put("content", entry.getContent());

            mapList.add(map);
        }

        diaryConfig.set("entries", mapList);

        try {
            diaryConfig.save(diaryFile);
        } catch (IOException e) {
            plugin.getLogger().warning("无法保存 diary.yml");
            e.printStackTrace();
        }
    }

    public DiaryEntry addEntry(Player player, String content) {
        DiaryEntry entry = new DiaryEntry(
                nextId,
                player.getUniqueId(),
                player.getName(),
                TimeUtil.getCurrentDateText(),
                content
        );

        nextId++;
        entries.add(entry);

        saveDiary();

        return entry;
    }

    public boolean deleteEntry(int id) {
        for (int i = 0; i < entries.size(); i++) {
            DiaryEntry entry = entries.get(i);

            if (entry.getId() == id) {
                entries.remove(i);
                saveDiary();
                return true;
            }
        }

        return false;
    }

    public List<DiaryEntry> getEntries() {
        return new ArrayList<DiaryEntry>(entries);
    }

    public List<DiaryEntry> getPageEntries(int page, int pageSize) {
        List<DiaryEntry> result = new ArrayList<DiaryEntry>();

        if (page <= 0 || pageSize <= 0) {
            return result;
        }

        int startIndex = (page - 1) * pageSize;
        int endIndex = startIndex + pageSize;

        if (startIndex >= entries.size()) {
            return result;
        }

        if (endIndex > entries.size()) {
            endIndex = entries.size();
        }

        for (int i = startIndex; i < endIndex; i++) {
            result.add(entries.get(i));
        }

        return result;
    }

    public int getTotalPages(int pageSize) {
        if (entries.isEmpty()) {
            return 1;
        }

        int totalPages = entries.size() / pageSize;

        if (entries.size() % pageSize != 0) {
            totalPages++;
        }

        return totalPages;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public void startWriting(UUID uuid) {
        waitingPlayers.add(uuid);
    }

    public void cancelWriting(UUID uuid) {
        waitingPlayers.remove(uuid);
    }

    public boolean isWriting(UUID uuid) {
        return waitingPlayers.contains(uuid);
    }
}