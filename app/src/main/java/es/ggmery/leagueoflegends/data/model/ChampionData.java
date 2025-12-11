package es.ggmery.leagueoflegends.data.model;

import java.util.Map;

public class ChampionData {
    public String id;
    public String key;
    public String name;
    public String title;
    public String lore;
    public Image image;

    public boolean isfavorite = false;

    // Getters
    public String getId() { return id; }
    public String getKey() { return key; }
    public String getName() { return name; }
    public String getTitle() { return title; }
    public String getLore() { return lore; }
    public Image getImage() { return image; }
}
