package com.example.lab11challange;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class SetariActivity extends AppCompatActivity {

    // Folosite si in AddActivity, ca sa fie sigur aceleasi chei
    public static final String FISIER_SETARI = "setari";
    public static final String CHEIE_DIMENSIUNE = "dimensiune";
    public static final String CHEIE_CULOARE = "culoare";
    public static final int DIMENSIUNE_IMPLICITA = 16;

    private SeekBar sbDimensiune;
    private Spinner spCuloare;
    private TextView tvDimensiune, tvExemplu;
    private int[] culori;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_setari);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvDimensiune = findViewById(R.id.tvDimensiune);
        tvExemplu = findViewById(R.id.tvExemplu);
        sbDimensiune = findViewById(R.id.sbDimensiune);
        spCuloare = findViewById(R.id.spCuloare);
        Button btnSalveaza = findViewById(R.id.btnSalveazaSetari);
        culori = getResources().getIntArray(R.array.valori_culori);

        // CITESC setarile salvate (al doilea parametru = valoarea implicita)
        SharedPreferences preferinte = getSharedPreferences(FISIER_SETARI, MODE_PRIVATE);
        sbDimensiune.setProgress(preferinte.getInt(CHEIE_DIMENSIUNE, DIMENSIUNE_IMPLICITA));
        int culoareSalvata = preferinte.getInt(CHEIE_CULOARE, culori[0]);
        for (int i = 0; i < culori.length; i++) {
            if (culori[i] == culoareSalvata) {
                spCuloare.setSelection(i);
            }
        }
        actualizeazaExemplu();

        sbDimensiune.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                actualizeazaExemplu();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        spCuloare.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                actualizeazaExemplu();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // SALVEZ setarile
        btnSalveaza.setOnClickListener(v -> {
            preferinte.edit()
                    .putInt(CHEIE_DIMENSIUNE, sbDimensiune.getProgress())
                    .putInt(CHEIE_CULOARE, culori[spCuloare.getSelectedItemPosition()])
                    .apply();
            finish();
        });
    }

    private void actualizeazaExemplu() {
        int dimensiune = sbDimensiune.getProgress();
        tvDimensiune.setText(getString(R.string.dimensiune_text, dimensiune));
        tvExemplu.setTextSize(TypedValue.COMPLEX_UNIT_SP, dimensiune);
        tvExemplu.setTextColor(culori[spCuloare.getSelectedItemPosition()]);
    }
}
