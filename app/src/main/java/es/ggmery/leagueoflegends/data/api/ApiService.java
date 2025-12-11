package es.ggmery.leagueoflegends.data.api;

import es.ggmery.leagueoflegends.data.model.ChampionListResponse;
import es.ggmery.leagueoflegends.data.model.ChampionDetailResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {
    @GET("cdn/15.24.1/data/es_ES/champion.json")
    Call<ChampionListResponse> getChampionList();

    @GET("cdn/15.24.1/data/es_ES/champion/{id}.json")
    Call<ChampionDetailResponse> getChampionDetail(@Path("id") String id);
}
