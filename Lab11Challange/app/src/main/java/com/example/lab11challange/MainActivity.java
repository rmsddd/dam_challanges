package com.example.lab11challange;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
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

import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<Ceas> ceasuri = new ArrayList<>();
    private ArrayAdapter<Ceas> adapter;

    // ADAUGARE: AddActivity a scris deja ceasul in fisier, aici doar recitesc lista
    private final ActivityResultLauncher<Intent> launcherAdaugare = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    incarcaDinFisier();
                }
            });

    // EDITARE: primesc ceasul modificat, il pun in locul celui vechi si rescriu fisierul
    private final ActivityResultLauncher<Intent> launcherEditare = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Ceas ceas = result.getData().getParcelableExtra("CEAS");
                    int pozitie = result.getData().getIntExtra("POZITIE", -1);
                    if (ceas != null && pozitie >= 0 && pozitie < ceasuri.size()) {
                        ceasuri.set(pozitie, ceas);
                        salveazaInFisier();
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

        Button btnAdauga = findViewById(R.id.btnAdauga);
        btnAdauga.setOnClickListener(v ->
                launcherAdaugare.launch(new Intent(MainActivity.this, AddActivity.class)));

        Button btnSetari = findViewById(R.id.btnSetari);
        btnSetari.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SetariActivity.class)));

        ListView lvCeasuri = findViewById(R.id.lvCeasuri);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ceasuri);
        lvCeasuri.setAdapter(adapter);
        incarcaDinFisier();

        // Click = deschid acelasi formular, dar cu ceasul existent
        lvCeasuri.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, AddActivity.class);
            intent.putExtra("CEAS", ceasuri.get(position));
            intent.putExtra("POZITIE", position);
            launcherEditare.launch(intent);
        });

        // Click lung = stergere
        lvCeasuri.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.stergere)
                    .setMessage(R.string.confirmare_stergere)
                    .setPositiveButton(R.string.da, (dialog, which) -> {
                        ceasuri.remove(position);
                        salveazaInFisier();
                    })
                    .setNegativeButton(R.string.nu, null)
                    .show();
            return true;
        });
    }

    private void incarcaDinFisier() {
        try {
            ceasuri.clear();
            ceasuri.addAll(FisierCeasuri.citeste(this));
        } catch (IOException e) {
            Toast.makeText(this, R.string.eroare_citire, Toast.LENGTH_LONG).show();
        }
        adapter.notifyDataSetChanged();
    }

    private void salveazaInFisier() {
        try {
            FisierCeasuri.salveazaTot(this, ceasuri);
            Toast.makeText(this, R.string.salvat, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, R.string.eroare_salvare, Toast.LENGTH_LONG).show();
        }
        adapter.notifyDataSetChanged();
    }
}
