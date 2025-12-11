package es.ggmery.leagueoflegends.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;

import es.ggmery.leagueoflegends.R;
import es.ggmery.leagueoflegends.data.api.ApiService;
import es.ggmery.leagueoflegends.data.api.RetrofitClient;
import es.ggmery.leagueoflegends.data.model.ChampionData;
import es.ggmery.leagueoflegends.data.model.ChampionDetailResponse;
import es.ggmery.leagueoflegends.data.repository.FavoriteManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChampionDetailFragment extends Fragment {

    private ImageView ivSplash, ivThumb;
    private TextView tvName, tvTitle, tvLore;
    private ImageButton btnFavDetail;
    private FavoriteManager favManager;
    private ChampionData champion;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_champion_detail, container, false);

        ivSplash = root.findViewById(R.id.ivSplash);
        ivThumb = root.findViewById(R.id.ivThumb);
        tvName = root.findViewById(R.id.tvName);
        tvTitle = root.findViewById(R.id.tvTitle);
        tvLore = root.findViewById(R.id.tvLore);
        btnFavDetail = root.findViewById(R.id.btnFavDetail);

        favManager = FavoriteManager.getInstance(requireContext());

        if (getArguments() != null && getArguments().containsKey("championId")) {
            String champId = getArguments().getString("championId");
            loadChampionDetail(champId);
        }

        return root;
    }

    private void loadChampionDetail(String id) {
        ApiService apiService = RetrofitClient.getInstance().create(ApiService.class);

        apiService.getChampionDetail(id).enqueue(new Callback<ChampionDetailResponse>() {
            @Override
            public void onResponse(Call<ChampionDetailResponse> call, Response<ChampionDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ChampionDetailResponse detailResponse = response.body();
                    // El JSON devuelve un mapa con el id como clave
                    champion = detailResponse.getData().get(id);

                    if (champion != null) {
                        tvName.setText(champion.getName());
                        tvTitle.setText(champion.getTitle());
                        tvLore.setText(champion.getLore());

                        Glide.with(requireContext())
                                .load("https://ddragon.leagueoflegends.com/cdn/img/champion/splash/" + champion.getId() + "_0.jpg")
                                .into(ivSplash);

                        Glide.with(requireContext())
                                .load("https://ddragon.leagueoflegends.com/cdn/15.24.1/img/champion/" + champion.getImage().getFull())
                                .into(ivThumb);

                        updateFavoriteIcon();

                        btnFavDetail.setOnClickListener(v -> {
                            favManager.toggle(champion.getId());
                            updateFavoriteIcon();
                        });
                    }
                } else {
                    Toast.makeText(requireContext(), "Error al cargar campeón", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ChampionDetailResponse> call, Throwable t) {
                Toast.makeText(requireContext(), "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateFavoriteIcon() {
        if (champion == null) return;

        if (favManager.isFavorite(champion.getId())) {
            btnFavDetail.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            btnFavDetail.setImageResource(android.R.drawable.btn_star_big_off);
        }
    }
}
