package com.example.lab12challange;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<Ceas> ceasuri = new ArrayList<>();
    private ArrayAdapter<Ceas> adapter;
    private BazaDate bazaDate;
    private EditText etText, etMinim, etMaxim;

    // 1. Primesc ceasul din formular si il inserez in baza de date
    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Ceas ceas = result.getData().getParcelableExtra("CEAS");
                    if (ceas != null) {
                        bazaDate.insereaza(ceas);
                        afiseaza(bazaDate.toate());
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

        bazaDate = new BazaDate(this);
        etText = findViewById(R.id.etText);
        etMinim = findViewById(R.id.etMinim);
        etMaxim = findViewById(R.id.etMaxim);

        ListView lvCeasuri = findViewById(R.id.lvCeasuri);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ceasuri);
        lvCeasuri.setAdapter(adapter);
        afiseaza(bazaDate.toate());

        // 1. Inserare
        findViewById(R.id.btnInsereaza).setOnClickListener(v ->
                launcher.launch(new Intent(MainActivity.this, AddActivity.class)));

        // 2. Toate
        findViewById(R.id.btnToate).setOnClickListener(v -> {
            ascundeTastatura(v);
            afiseaza(bazaDate.toate());
        });

        // 3. Marca egala cu textul
        findViewById(R.id.btnMarca).setOnClickListener(v -> {
            if (esteGol(etText)) return;
            ascundeTastatura(v);
            afiseaza(bazaDate.dupaMarca(text(etText)));
            mesaj(getString(R.string.gasite, ceasuri.size()));
        });

        // 4. Pret intre minim si maxim
        findViewById(R.id.btnInterval).setOnClickListener(v -> {
            if (esteGol(etMinim) || esteGol(etMaxim)) return;
            ascundeTastatura(v);
            afiseaza(bazaDate.dupaInterval(numar(etMinim), numar(etMaxim)));
            mesaj(getString(R.string.gasite, ceasuri.size()));
        });

        // 5. Stergere: utilizatorul alege mai mare sau mai mic decat pragul
        findViewById(R.id.btnSterge).setOnClickListener(v -> {
            if (esteGol(etMinim)) return;
            ascundeTastatura(v);
            int prag = numar(etMinim);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.titlu_stergere)
                    .setPositiveButton(getString(R.string.mai_mari, prag),
                            (dialog, which) -> dupaStergere(bazaDate.stergeMaiMari(prag)))
                    .setNegativeButton(getString(R.string.mai_mici, prag),
                            (dialog, which) -> dupaStergere(bazaDate.stergeMaiMici(prag)))
                    .setNeutralButton(R.string.renunta, null)
                    .show();
        });

        // 6. Pret + 1 unde marca incepe cu litera
        findViewById(R.id.btnIncrementeaza).setOnClickListener(v -> {
            if (esteGol(etText)) return;
            ascundeTastatura(v);
            int modificate = bazaDate.incrementeazaPret(text(etText).substring(0, 1));   // doar prima litera
            afiseaza(bazaDate.toate());
            mesaj(getString(R.string.modificate, modificate));
        });
    }

    private void dupaStergere(int sterse) {
        afiseaza(bazaDate.toate());
        mesaj(getString(R.string.sterse, sterse));
    }

    // Inlocuieste continutul ListView-ului
    private void afiseaza(List<Ceas> rezultat) {
        ceasuri.clear();
        ceasuri.addAll(rezultat);
        adapter.notifyDataSetChanged();
    }

    private String text(EditText camp) {
        return camp.getText().toString().trim();
    }

    private int numar(EditText camp) {
        return Integer.parseInt(text(camp));
    }

    private boolean esteGol(EditText camp) {
        if (text(camp).isEmpty()) {
            camp.setError(getString(R.string.camp_obligatoriu));
            camp.requestFocus();
            return true;
        }
        return false;
    }

    private void mesaj(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    // Ca lista sa fie vizibila dupa apasarea unui buton
    private void ascundeTastatura(View view) {
        WindowCompat.getInsetsController(getWindow(), view).hide(WindowInsetsCompat.Type.ime());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        bazaDate.close();
    }
}
