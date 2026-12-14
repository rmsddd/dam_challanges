package com.example.lab06challange;

import android.os.Bundle;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private String textPrimit = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);                       // Toolbar-ul devine bara de sus

        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);            // ☰ deschide/închide sertarul
        toggle.syncState();                                // desenează iconița ☰



        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_fragment1) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new Fragment1())
                        .addToBackStack(null)
                        .commit();
            } else if (item.getItemId() == R.id.nav_fragment2) {
                // Cerința 5: trimit textul în Fragment2 prin setArguments
                Fragment2 fragment2 = new Fragment2();
                Bundle argumente = new Bundle();
                argumente.putString("TEXT", textPrimit);
                fragment2.setArguments(argumente);

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment2)
                        .addToBackStack(null)
                        .commit();
            }
            drawerLayout.closeDrawer(GravityCompat.START);  // închid sertarul
            return true;
        });

        getSupportFragmentManager().setFragmentResultListener("cheieText", this,
                (requestKey, bundle) -> textPrimit = bundle.getString("TEXT"));

    }
}