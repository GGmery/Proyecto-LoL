package es.ggmery.leagueoflegends.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import es.ggmery.leagueoflegends.data.model.ChampionData;
import es.ggmery.leagueoflegends.data.repository.ChampionRepository;
import es.ggmery.leagueoflegends.data.repository.FavoriteManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ChampionViewModel extends AndroidViewModel {
    private ChampionRepository repo = ChampionRepository.getInstance();
    private FavoriteManager favoriteManager;

    private MutableLiveData<List<ChampionData>> fullList = new MutableLiveData<>();
    private MutableLiveData<List<ChampionData>> pagedList = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<ChampionData> selectedChampion = new MutableLiveData<>();
    private MutableLiveData<String> error = new MutableLiveData<>();

    private int pageSize = 30;
    private int currentPage = 0;
    private boolean showingFavoritesOnly = false;

    public ChampionViewModel(@NonNull Application application){
        super(application);
        favoriteManager = FavoriteManager.getInstance(application);
    }

    public LiveData<List<ChampionData>> getChampions(){ return pagedList; }
    public LiveData<ChampionData> getSelectedChampion(){ return selectedChampion; }
    public LiveData<String> getError(){ return error; }

    public void loadChampions(){
        repo.fetchChampionList(new androidx.lifecycle.MutableLiveData<List<ChampionData>>() {
            // unused
        }, error);

        // repo.fetchChampionList updates via callback; but we need to intercept results.
        // To integrate cleanly, we modify repo.fetchChampionList to accept a callback
        // However to avoid changing too mucho, we'll instead call repo.fetchChampionList and
        // then the repository will post to a provided MutableLiveData - simpler: create an adapter method in repo.
        // For now, call a helper method below to fetch and process.
        repo.fetchChampionList(new androidx.lifecycle.MutableLiveData<List<ChampionData>>(){
            @Override
            public void postValue(List<ChampionData> value){
                fullList.postValue(value);
                // reset pagination
                currentPage = 0;
                List<ChampionData> first = getPage(value, 0);
                pagedList.postValue(first);
            }
        }, error);
    }

    private List<ChampionData> getPage(List<ChampionData> source, int page){
        if (source == null) return new ArrayList<>();
        if (showingFavoritesOnly){
            Set<String> favs = favoriteManager.getFavorites();
            List<ChampionData> favList = new ArrayList<>();
            for (ChampionData c: source) if (favs.contains(c.id)) favList.add(c);
            return favList; // when showing favorites we show all favorites at once
        }
        int from = page * pageSize;
        int to = Math.min(source.size(), from + pageSize);
        if (from >= source.size()) return new ArrayList<>();
        return new ArrayList<>(source.subList(from, to));
    }

    public void loadNextPage(){
        if (showingFavoritesOnly) return; // nothing to paginate
        List<ChampionData> source = fullList.getValue();
        if (source == null) return;
        currentPage++;
        List<ChampionData> next = getPage(source, currentPage);
        if (next.isEmpty()){
            // nothing more
            currentPage--;
            return;
        }
        List<ChampionData> current = pagedList.getValue();
        if (current == null) current = new ArrayList<>();
        current.addAll(next);
        pagedList.postValue(current);
    }

    public void loadChampionDetail(String id){
        repo.fetchChampionDetail(id, selectedChampion, error);
    }

    public ChampionData findByName(String name){
        List<ChampionData> list = fullList.getValue();
        if (list == null) return null;
        for (ChampionData c : list){
            if (c.name.equalsIgnoreCase(name) || c.id.equalsIgnoreCase(name)) return c;
        }
        return null;
    }

    // FAVORITES

    public boolean isFavorite(String id){
        return favoriteManager.isFavorite(id);
    }

    public void toggleFavorite(String id){
        favoriteManager.toggle(id);
        // when favorites change and we are showing favorites, refresh
        if (showingFavoritesOnly){
            List<ChampionData> all = fullList.getValue();
            pagedList.postValue(getPage(all, 0));
        } else {
            // to update UI state, re-post current pagedList
            List<ChampionData> copy = pagedList.getValue();
            if (copy != null) pagedList.postValue(new ArrayList<>(copy));
        }
    }

    public void showFavoritesOnly(boolean show){
        showingFavoritesOnly = show;
        List<ChampionData> all = fullList.getValue();
        pagedList.postValue(getPage(all, 0));
    }
}
