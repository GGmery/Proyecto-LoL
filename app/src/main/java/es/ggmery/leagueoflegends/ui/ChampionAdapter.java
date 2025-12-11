package es.ggmery.leagueoflegends.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import es.ggmery.leagueoflegends.R;
import es.ggmery.leagueoflegends.data.model.ChampionData;
import es.ggmery.leagueoflegends.data.repository.FavoriteManager;

public class ChampionAdapter extends RecyclerView.Adapter<ChampionAdapter.ViewHolder> {

    private final List<ChampionData> champions;

    public ChampionAdapter(List<ChampionData> champions) {
        this.champions = champions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_champion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChampionData champ = champions.get(position);
        holder.bind(champ);
    }

    @Override
    public int getItemCount() {
        return champions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgThumb;
        private final TextView tvName;
        private final ImageButton btnFav;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgThumb = itemView.findViewById(R.id.imgThumb);
            tvName = itemView.findViewById(R.id.tvName);
            btnFav = itemView.findViewById(R.id.btnFav);
        }

        void bind(ChampionData champ) {
            tvName.setText(champ.getName());

            // Cargar imagen con Glide
            Glide.with(itemView.getContext())
                    .load("https://ddragon.leagueoflegends.com/cdn/15.24.1/img/champion/" + champ.getImage().getFull())
                    .into(imgThumb);

            FavoriteManager favManager = FavoriteManager.getInstance(itemView.getContext());

            // Estado inicial del favorito
            if (favManager.isFavorite(champ.getId())) {
                btnFav.setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                btnFav.setImageResource(android.R.drawable.btn_star_big_off);
            }

            // Click para alternar favorito
            btnFav.setOnClickListener(v -> {
                favManager.toggle(champ.getId());

                if (favManager.isFavorite(champ.getId())) {
                    btnFav.setImageResource(android.R.drawable.btn_star_big_on);
                } else {
                    btnFav.setImageResource(android.R.drawable.btn_star_big_off);
                }
            });
        }
    }
}
