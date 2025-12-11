package es.ggmery.leagueoflegends.data.model;
import java.util.List;
public class Champion {
    public String id;
    public String key;
    public String name;
    public String title;
    public String blurb;
    public Info info;
    public Image image;
    public List<String> tags;
    public String partype;
    public Stats stats;

    // Getters
    public String getId() { return id; }
    public String getKey() { return key; }
    public String getName() { return name; }
    public String getTitle() { return title; }
    public String getBlurb() { return blurb; }
    public Info getInfo() { return info; }
    public Image getImage() { return image; }
    public List<String> getTags() { return tags; }
    public String getPartype() { return partype; }
    public Stats getStats() { return stats; }
}
