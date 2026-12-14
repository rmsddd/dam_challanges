package com.example.lab12challange;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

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
        CheckBox cbSmart = findViewById(R.id.cbSmart);
        RadioGroup rgTip = findViewById(R.id.rgTip);
        DatePicker dpData = findViewById(R.id.dpData);
        Button btnSalveaza = findViewById(R.id.btnSalveaza);

        btnSalveaza.setOnClickListener(v -> {
            String marca = etMarca.getText().toString().trim();
            String pret = etPret.getText().toString().trim();
            if (marca.isEmpty()) {
                etMarca.setError(getString(R.string.camp_obligatoriu));
                etMarca.requestFocus();
                return;
            }
            if (pret.isEmpty()) {
                etPret.setError(getString(R.string.camp_obligatoriu));
                etPret.requestFocus();
                return;
            }
            String tip = (rgTip.getCheckedRadioButtonId() == R.id.rbDigital) ? "Digital" : "Analogic";
            String data = dpData.getDayOfMonth() + "/" + (dpData.getMonth() + 1) + "/" + dpData.getYear();
            Ceas ceas = new Ceas(marca, Integer.parseInt(pret), cbSmart.isChecked(), tip, data);

            Intent rezultat = new Intent();
            rezultat.putExtra("CEAS", ceas);
            setResult(RESULT_OK, rezultat);
            finish();
        });
    }
}
