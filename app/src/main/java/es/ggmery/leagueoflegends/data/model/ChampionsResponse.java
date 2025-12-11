package es.ggmery.leagueoflegends.data.model;
import java.util.Map;

public class ChampionsResponse {
    public String type;
    public String format;
    public String version;
    public Map<String, Champion> data;
}
