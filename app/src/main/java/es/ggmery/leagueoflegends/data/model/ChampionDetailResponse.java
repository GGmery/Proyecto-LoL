package es.ggmery.leagueoflegends.data.model;

import java.util.Map;

public class ChampionDetailResponse {
    public Map<String, ChampionData> data; // data contains a single key

    public Map<String, ChampionData> getData() {
        return data;
    }
}
