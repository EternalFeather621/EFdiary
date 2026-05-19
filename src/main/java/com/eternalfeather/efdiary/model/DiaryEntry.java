package com.eternalfeather.efdiary.model;

import java.util.UUID;

public class DiaryEntry {

    private final int id;
    private final UUID uuid;
    private final String playerName;
    private final String dateText;
    private final String content;

    public DiaryEntry(int id, UUID uuid, String playerName, String dateText, String content) {
        this.id = id;
        this.uuid = uuid;
        this.playerName = playerName;
        this.dateText = dateText;
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getDateText() {
        return dateText;
    }

    public String getContent() {
        return content;
    }
}