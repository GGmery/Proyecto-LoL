package es.ggmery.leagueoflegends;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import es.ggmery.leagueoflegends.databinding.ActivityMainBinding;
import es.ggmery.leagueoflegends.ui.ChampionListFragment;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();

        NavigationUI.setupWithNavController(binding.bottomNav, navController);

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            binding.toolbar.setTitle(destination.getLabel());
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_favorites) {
            Fragment current = getSupportFragmentManager()
                    .findFragmentById(R.id.nav_host_fragment)
                    .getChildFragmentManager()
                    .getFragments()
                    .get(0);

            if (current instanceof ChampionListFragment) {
                ChampionListFragment listFragment = (ChampionListFragment) current;
                boolean newState = !listFragment.isShowingFavorites();
                listFragment.setShowFavorites(newState);
                listFragment.fetchChampions();

                item.setIcon(newState
                        ? android.R.drawable.btn_star_big_on
                        : android.R.drawable.btn_star_big_off);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
