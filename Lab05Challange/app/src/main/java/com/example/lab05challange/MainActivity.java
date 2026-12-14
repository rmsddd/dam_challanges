package com.example.lab05challange;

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

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<Ceas> ceasuri = new ArrayList<>();
    private ArrayAdapter<Ceas> adapter;

    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Ceas ceas = result.getData().getParcelableExtra("CEAS");
                    if (ceas != null) {
                        ceasuri.add(ceas);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Adăugat: " + ceas, Toast.LENGTH_LONG).show();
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
                launcher.launch(new Intent(MainActivity.this, AddActivity.class)));


        ListView lvCeasuri = findViewById(R.id.lvCeasuri);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ceasuri);
        lvCeasuri.setAdapter(adapter);



        lvCeasuri.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, DetaliiActivity.class);
            intent.putExtra("CEAS", ceasuri.get(position));
            startActivity(intent);
        });
        lvCeasuri.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setTitle("Ștergere")
                    .setMessage("Sigur vrei să ștergi elementul?")
                    .setPositiveButton("Da", (dialog, which) -> {
                        ceasuri.remove(position);          // îl scot din listă
                        adapter.notifyDataSetChanged();    // reîmprospătez ListView-ul
                    })
                    .setNegativeButton("Nu", null)         // null = doar închide dialogul
                    .show();
            return true;   // am tratat long click-ul, nu mai deschide și detaliile
        });

    }
}