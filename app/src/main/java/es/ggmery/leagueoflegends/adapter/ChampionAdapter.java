package es.ggmery.leagueoflegends.adapter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import es.ggmery.leagueoflegends.R;
import es.ggmery.leagueoflegends.data.model.ChampionData;
import es.ggmery.leagueoflegends.databinding.ItemChampionBinding;

public class ChampionAdapter extends RecyclerView.Adapter<ChampionAdapter.ChampionViewHolder> {

    private List<ChampionData> champions;

    public ChampionAdapter(List<ChampionData> champions) {
        this.champions = champions;
    }

    @NonNull
    @Override
    public ChampionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChampionBinding binding = ItemChampionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ChampionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChampionViewHolder holder, int position) {
        ChampionData champion = champions.get(position);

        // Bind data
        holder.binding.setChamp(champion);

        // Cargar imagen con Glide
        String thumbUrl = "https://ddragon.leagueoflegends.com/cdn/15.24.1/img/champion/" + champion.getImage().getFull();
        Glide.with(holder.binding.imgThumb.getContext())
                .load(thumbUrl)
                .into(holder.binding.imgThumb);

        holder.binding.executePendingBindings();

        // Click en todo el item para ir a detalle
        holder.binding.getRoot().setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("championId", champion.getId());
            Navigation.findNavController(holder.binding.getRoot())
                    .navigate(R.id.championDetailFragment, bundle);
        });
    }

    @Override
    public int getItemCount() {
        return champions.size();
    }

    static class ChampionViewHolder extends RecyclerView.ViewHolder {
        ItemChampionBinding binding;

        public ChampionViewHolder(@NonNull ItemChampionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
