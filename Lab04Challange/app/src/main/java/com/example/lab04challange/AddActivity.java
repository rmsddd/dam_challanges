package com.example.lab04challange;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class AddActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime() = tastatura, ca formularul sa poata fi derulat cand e deschisa
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etMarca = findViewById(R.id.etMarca);
        EditText etPret = findViewById(R.id.etPret);
        RadioGroup rgTip = findViewById(R.id.rgTip);
        Spinner spMaterial = findViewById(R.id.spMaterial);
        Switch swSmart = findViewById(R.id.swSmart);
        CheckBox cbApa = findViewById(R.id.cbApa);
        CheckBox cbCronometru = findViewById(R.id.cbCronometru);
        CheckBox cbCutie = findViewById(R.id.cbCutie);
        RatingBar rbRating = findViewById(R.id.rbRating);
        Button btnSalveaza = findViewById(R.id.btnSalveaza);

        btnSalveaza.setOnClickListener(v -> {
            // 1. Validare
            String marca = etMarca.getText().toString().trim();
            String pretText = etPret.getText().toString().trim();
            if (marca.isEmpty()) {
                etMarca.setError(getString(R.string.camp_obligatoriu));
                etMarca.requestFocus();
                return;
            }
            if (pretText.isEmpty()) {
                etPret.setError(getString(R.string.camp_obligatoriu));
                etPret.requestFocus();
                return;
            }

            // 2. Citesc restul formularului
            int pret = Integer.parseInt(pretText);
            RadioButton rbAles = findViewById(rgTip.getCheckedRadioButtonId());
            String tip = rbAles.getText().toString();
            String material = spMaterial.getSelectedItem().toString();
            boolean esteSmart = swSmart.isChecked();
            float rating = rbRating.getRating();

            ArrayList<String> optiuni = new ArrayList<>();
            if (cbApa.isChecked()) optiuni.add(cbApa.getText().toString());
            if (cbCronometru.isChecked()) optiuni.add(cbCronometru.getText().toString());
            if (cbCutie.isChecked()) optiuni.add(cbCutie.getText().toString());

            // 3. Creez obiectul
            Ceas ceas = new Ceas(marca, pret, tip, material, esteSmart,
                    optiuni.toArray(new String[0]), rating);

            // 4. Il trimit inapoi si inchid activitatea
            Intent rezultat = new Intent();
            rezultat.putExtra("CEAS", ceas);
            setResult(RESULT_OK, rezultat);
            finish();
        });
    }
}
