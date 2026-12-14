package com.example.lab11challange;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;

// Acelasi formular pentru ADAUGARE (fara extra) si EDITARE (cu extra "CEAS" si "POZITIE")
public class AddActivity extends AppCompatActivity {

    private EditText etMarca, etPret;
    private CheckBox cbSmart;
    private RadioGroup rgTip;
    private DatePicker dpData;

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

        etMarca = findViewById(R.id.etMarca);
        etPret = findViewById(R.id.etPret);
        cbSmart = findViewById(R.id.cbSmart);
        rgTip = findViewById(R.id.rgTip);
        dpData = findViewById(R.id.dpData);
        Button btnSalveaza = findViewById(R.id.btnSalveaza);

        // Setarile alese de utilizator
        SharedPreferences preferinte = getSharedPreferences(SetariActivity.FISIER_SETARI, MODE_PRIVATE);
        int dimensiune = preferinte.getInt(SetariActivity.CHEIE_DIMENSIUNE, SetariActivity.DIMENSIUNE_IMPLICITA);
        int culoare = preferinte.getInt(SetariActivity.CHEIE_CULOARE, getColor(R.color.black));
        aplicaSetari(findViewById(R.id.formular), dimensiune, culoare);

        Ceas ceasExistent = getIntent().getParcelableExtra("CEAS");
        boolean esteEditare = ceasExistent != null;
        if (esteEditare && savedInstanceState == null) {
            completeazaFormular(ceasExistent);
        }

        btnSalveaza.setOnClickListener(v -> {
            Ceas ceas = citesteFormular();
            if (ceas == null) {
                return;   // formular incomplet
            }

            Intent rezultat = new Intent();
            if (esteEditare) {
                // MainActivity inlocuieste ceasul vechi si rescrie fisierul
                rezultat.putExtra("CEAS", ceas);
                rezultat.putExtra("POZITIE", getIntent().getIntExtra("POZITIE", -1));
            } else {
                try {
                    FisierCeasuri.adauga(this, ceas);   // ceas nou: il adaug in fisier
                    Toast.makeText(this, R.string.salvat, Toast.LENGTH_SHORT).show();
                } catch (IOException e) {
                    Toast.makeText(this, R.string.eroare_salvare, Toast.LENGTH_LONG).show();
                    return;
                }
            }
            setResult(RESULT_OK, rezultat);
            finish();
        });
    }

    // Parcurge toate elementele din formular si schimba textele
    private void aplicaSetari(View view, int dimensiune, int culoare) {
        if (view instanceof DatePicker) {
            return;   // are aspectul lui propriu
        }
        if (view instanceof TextView) {   // si EditText, CheckBox, RadioButton, Button sunt TextView-uri
            TextView text = (TextView) view;
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, dimensiune);
            if (view.getId() != R.id.btnSalveaza) {   // butonul ramane alb pe mov, ca sa se citeasca
                text.setTextColor(culoare);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup grup = (ViewGroup) view;
            for (int i = 0; i < grup.getChildCount(); i++) {
                aplicaSetari(grup.getChildAt(i), dimensiune, culoare);
            }
        }
    }

    private void completeazaFormular(Ceas ceas) {
        etMarca.setText(ceas.getMarca());
        etPret.setText(String.valueOf(ceas.getPret()));
        cbSmart.setChecked(ceas.isEsteSmart());
        rgTip.check(ceas.getTip().equals("Digital") ? R.id.rbDigital : R.id.rbAnalogic);

        String[] data = ceas.getDataCumpararii().split("/");   // zi/luna/an
        dpData.updateDate(Integer.parseInt(data[2]),
                Integer.parseInt(data[1]) - 1,                 // lunile incep de la 0
                Integer.parseInt(data[0]));
    }

    private Ceas citesteFormular() {
        String marca = etMarca.getText().toString().trim();
        String pret = etPret.getText().toString().trim();
        if (marca.isEmpty()) {
            etMarca.setError(getString(R.string.camp_obligatoriu));
            etMarca.requestFocus();
            return null;
        }
        if (pret.isEmpty()) {
            etPret.setError(getString(R.string.camp_obligatoriu));
            etPret.requestFocus();
            return null;
        }
        String tip = (rgTip.getCheckedRadioButtonId() == R.id.rbDigital) ? "Digital" : "Analogic";
        String data = dpData.getDayOfMonth() + "/" + (dpData.getMonth() + 1) + "/" + dpData.getYear();
        return new Ceas(marca, Integer.parseInt(pret), cbSmart.isChecked(), tip, data);
    }
}
