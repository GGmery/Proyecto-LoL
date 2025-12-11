package es.ggmery.leagueoflegends.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class ChampionListResponse {

    @SerializedName("type")
    private String type;

    @SerializedName("format")
    private String format;

    @SerializedName("version")
    private String version;

    @SerializedName("data")
    private Map<String, ChampionData> data;

    public String getType() { return type; }
    public String getFormat() { return format; }
    public String getVersion() { return version; }
    public Map<String, ChampionData> getData() { return data; }

    public void setType(String type) { this.type = type; }
    public void setFormat(String format) { this.format = format; }
    public void setVersion(String version) { this.version = version; }
    public void setData(Map<String, ChampionData> data) { this.data = data; }
}
