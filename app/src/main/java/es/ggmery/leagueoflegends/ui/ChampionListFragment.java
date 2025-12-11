package es.ggmery.leagueoflegends.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import es.ggmery.leagueoflegends.data.api.ApiService;
import es.ggmery.leagueoflegends.data.api.RetrofitClient;
import es.ggmery.leagueoflegends.data.model.ChampionData;
import es.ggmery.leagueoflegends.data.model.ChampionListResponse;
import es.ggmery.leagueoflegends.data.repository.FavoriteManager;
import es.ggmery.leagueoflegends.databinding.FragmentChampionListBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChampionListFragment extends Fragment {

    private FragmentChampionListBinding binding;
    private ChampionAdapter adapter;
    private List<ChampionData> champions = new ArrayList<>();

    private boolean showFavorites = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChampionListBinding.inflate(inflater, container, false);

        binding.recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ChampionAdapter(champions);
        binding.recycler.setAdapter(adapter);

        binding.swipe.setOnRefreshListener(this::fetchChampions);

        fetchChampions();

        return binding.getRoot();
    }

    public void fetchChampions() {
        binding.progress.setVisibility(View.VISIBLE);

        ApiService apiService = RetrofitClient.getInstance().create(ApiService.class);
        apiService.getChampionList().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<ChampionListResponse> call, Response<ChampionListResponse> response) {
                binding.progress.setVisibility(View.GONE);
                binding.swipe.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    champions.clear();
                    champions.addAll(response.body().getData().values());

                    if (showFavorites) {
                        Set<String> favIds = FavoriteManager.getInstance(requireContext()).getFavorites();
                        List<ChampionData> favList = new ArrayList<>();
                        for (ChampionData champ : champions) {
                            if (favIds.contains(champ.getId())) {
                                favList.add(champ);
                            }
                        }
                        champions.clear();
                        champions.addAll(favList);
                    }

                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ChampionListResponse> call, Throwable t) {
                t.printStackTrace();
                binding.progress.setVisibility(View.GONE);
                binding.swipe.setRefreshing(false);
            }
        });
    }
    public void setShowFavorites(boolean showFavorites) {
        this.showFavorites = showFavorites;
    }

    public boolean isShowingFavorites() {
        return showFavorites;
    }
}
