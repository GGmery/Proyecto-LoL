package es.ggmery.leagueoflegends.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.SearchView;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import es.ggmery.leagueoflegends.R;
import es.ggmery.leagueoflegends.databinding.FragmentChampionSearchBinding;
import es.ggmery.leagueoflegends.viewmodel.ChampionViewModel;

public class ChampionSearchFragment extends Fragment {
    private FragmentChampionSearchBinding binding;
    private ChampionViewModel vm;

    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_champion_search, container, false);
        vm = new ViewModelProvider(requireActivity()).get(ChampionViewModel.class);

        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener(){
            @Override public boolean onQueryTextSubmit(String query){
                doSearch(query);
                return true;
            }
            @Override public boolean onQueryTextChange(String newText){
                return false;
            }
        });

        return binding.getRoot();
    }

    private void doSearch(String q){
        // Try to find locally first
        if (vm.getChampions().getValue() == null) vm.loadChampions();
        if (vm.findByName(q) != null){
            String id = vm.findByName(q).getId();
            Bundle b = new Bundle();
            b.putString("championId", id);
            NavHostFragment.findNavController(this).navigate(R.id.championDetailFragment, b);
        } else {
            // fallback: try to load detail from API directly (champion id is case-sensitive: proper id like "Aatrox")
            // We'll try capitalizing first letter
            String candidate =  q.substring(0,1).toUpperCase() + q.substring(1).toLowerCase();
            vm.loadChampionDetail(candidate);
            vm.getSelectedChampion().observe(getViewLifecycleOwner(), c -> {
                if (c!=null) {
                    Bundle b = new Bundle();
                    b.putString("championId", c.getId());
                    NavHostFragment.findNavController(this).navigate(R.id.championDetailFragment, b);
                }
            });
        }
    }
}
