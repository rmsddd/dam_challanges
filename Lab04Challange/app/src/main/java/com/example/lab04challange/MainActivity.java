package com.example.lab04challange;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvMarca, tvPret, tvTip, tvMaterial, tvSmart, tvOptiuni, tvRating;

    // Deschide AddActivity si primeste inapoi obiectul Ceas
    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Ceas ceas = result.getData().getParcelableExtra("CEAS");
                    if (ceas != null) {
                        afiseaza(ceas);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvMarca = findViewById(R.id.tvMarca);
        tvPret = findViewById(R.id.tvPret);
        tvTip = findViewById(R.id.tvTip);
        tvMaterial = findViewById(R.id.tvMaterial);
        tvSmart = findViewById(R.id.tvSmart);
        tvOptiuni = findViewById(R.id.tvOptiuni);
        tvRating = findViewById(R.id.tvRating);

        Button btnAdauga = findViewById(R.id.btnAdauga);
        btnAdauga.setOnClickListener(v ->
                launcher.launch(new Intent(MainActivity.this, AddActivity.class)));
    }

    // Pune fiecare atribut in TextView-ul lui
    private void afiseaza(Ceas ceas) {
        String smart = getString(ceas.isEsteSmart() ? R.string.da : R.string.nu);
        String optiuni = ceas.getOptiuniExtra().length == 0
                ? getString(R.string.fara_optiuni)
                : String.join(", ", ceas.getOptiuniExtra());

        tvMarca.setText(getString(R.string.afisare_marca, ceas.getMarca()));
        tvPret.setText(getString(R.string.afisare_pret, ceas.getPret()));
        tvTip.setText(getString(R.string.afisare_tip, ceas.getTip()));
        tvMaterial.setText(getString(R.string.afisare_material, ceas.getMaterial()));
        tvSmart.setText(getString(R.string.afisare_smart, smart));
        tvOptiuni.setText(getString(R.string.afisare_optiuni, optiuni));
        tvRating.setText(getString(R.string.afisare_rating, ceas.getRating()));
    }
}
