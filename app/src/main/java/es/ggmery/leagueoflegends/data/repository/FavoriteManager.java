package es.ggmery.leagueoflegends.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoriteManager {
    private static final String PREFS = "lol_favorites";
    private static final String KEY_SET = "favorites_set";
    private static FavoriteManager instance;
    private final SharedPreferences prefs;

    private FavoriteManager(Context ctx){
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static FavoriteManager getInstance(Context ctx){
        if (instance == null) instance = new FavoriteManager(ctx);
        return instance;
    }

    public Set<String> getFavorites(){
        return new HashSet<>(prefs.getStringSet(KEY_SET, new HashSet<>()));
    }

    public boolean isFavorite(String id){
        return getFavorites().contains(id);
    }

    public void toggle(String id){
        if (isFavorite(id)) {
            remove(id);
        } else {
            add(id);
        }
    }

    public void add(String id){
        Set<String> set = getFavorites();
        set.add(id);
        prefs.edit().putStringSet(KEY_SET, set).apply();
    }

    public void remove(String id){
        Set<String> set = getFavorites();
        set.remove(id);
        prefs.edit().putStringSet(KEY_SET, set).apply();
    }

    public void clear(){
        prefs.edit().remove(KEY_SET).apply();
    }
}
