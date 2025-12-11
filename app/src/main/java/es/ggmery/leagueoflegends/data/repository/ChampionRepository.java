package es.ggmery.leagueoflegends.data.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;
import es.ggmery.leagueoflegends.data.api.ApiService;
import es.ggmery.leagueoflegends.data.model.ChampionData;
import es.ggmery.leagueoflegends.data.model.ChampionDetailResponse;
import es.ggmery.leagueoflegends.data.model.ChampionListResponse;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

public class ChampionRepository {
    private static ChampionRepository instance;
    private ApiService api;

    private ChampionRepository(){
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://ddragon.leagueoflegends.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(ApiService.class);
    }

    public static ChampionRepository getInstance(){
        if (instance == null) instance = new ChampionRepository();
        return instance;
    }

    public void fetchChampionList(MutableLiveData<List<ChampionData>> liveData, MutableLiveData<String> error){
        api.getChampionList().enqueue(new Callback<ChampionListResponse>() {
            @Override public void onResponse(Call<ChampionListResponse> call, Response<ChampionListResponse> response) {
                if (response.isSuccessful() && response.body()!=null){
                    List<ChampionData> list = new ArrayList<>(response.body().getData().values());
                    liveData.postValue(list);
                } else {
                    error.postValue("Error en lista: " + response.code());
                }
            }
            @Override public void onFailure(Call<ChampionListResponse> call, Throwable t) {
                error.postValue(t.getMessage());
            }
        });
    }

    public void fetchChampionDetail(String id, MutableLiveData<ChampionData> liveData, MutableLiveData<String> error){
        api.getChampionDetail(id).enqueue(new Callback<ChampionDetailResponse>() {
            @Override public void onResponse(Call<ChampionDetailResponse> call, Response<ChampionDetailResponse> response) {
                if (response.isSuccessful() && response.body()!=null){
                    ChampionData data = response.body().data.values().iterator().next();
                    liveData.postValue(data);
                } else {
                    error.postValue("Error detalle: " + response.code());
                }
            }
            @Override public void onFailure(Call<ChampionDetailResponse> call, Throwable t) {
                error.postValue(t.getMessage());
            }
        });
    }
}
