package com.example.lab09challange;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // Endpoint temporar Beeceptor (expira la 30 de zile). JSON-ul e si in ceasuri.json
    private static final String URL_CEASURI = "https://mp9e9f0150579406cb4b.free.beeceptor.com/ceasuri";

    private final ArrayList<Ceas> ceasuri = new ArrayList<>();
    private ArrayAdapter<Ceas> adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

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

        ListView lvCeasuri = findViewById(R.id.lvCeasuri);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ceasuri);
        lvCeasuri.setAdapter(adapter);

        Button btnIncarca = findViewById(R.id.btnIncarca);
        btnIncarca.setOnClickListener(v -> incarcaCeasuri());
    }

    private void incarcaCeasuri() {
        executor.execute(() -> {                                   // in FUNDAL
            try {
                String json = descarca(URL_CEASURI);
                List<Ceas> rezultat = parseaza(json);
                handler.post(() -> afiseaza(rezultat));            // pe firul PRINCIPAL
            } catch (IOException e) {
                handler.post(() -> arataMesaj(getString(R.string.eroare_descarcare)));
            } catch (JSONException e) {
                handler.post(() -> arataMesaj(getString(R.string.eroare_json)));
            }
        });
    }

    // Descarca tot raspunsul ca text
    private String descarca(String adresa) throws IOException {
        HttpURLConnection conexiune = (HttpURLConnection) new URL(adresa).openConnection();
        conexiune.setConnectTimeout(10000);   // 10 secunde
        conexiune.setReadTimeout(10000);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conexiune.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder rezultat = new StringBuilder();
            String linie;
            while ((linie = reader.readLine()) != null) {
                rezultat.append(linie).append("\n");
            }
            return rezultat.toString();
        } finally {
            conexiune.disconnect();
        }
    }

    // Transforma textul JSON in obiecte: [ ] = JSONArray, { } = JSONObject
    private List<Ceas> parseaza(String json) throws JSONException {
        List<Ceas> rezultat = new ArrayList<>();
        JSONArray vector = new JSONArray(json);
        for (int i = 0; i < vector.length(); i++) {
            JSONObject obiect = vector.getJSONObject(i);
            Ceas ceas = new Ceas();
            ceas.setMarca(obiect.getString("marca"));
            ceas.setPret(obiect.getInt("pret"));
            ceas.setEsteSmart(obiect.getBoolean("esteSmart"));
            ceas.setTip(obiect.getString("tip"));
            ceas.setDataCumpararii(obiect.getString("dataCumpararii"));
            rezultat.add(ceas);
        }
        return rezultat;
    }

    private void afiseaza(List<Ceas> ceasuriNoi) {
        ceasuri.clear();                   // ca sa nu se dubleze la a doua apasare
        ceasuri.addAll(ceasuriNoi);
        adapter.notifyDataSetChanged();
        arataMesaj(getString(R.string.elemente_incarcate, ceasuri.size()));
    }

    private void arataMesaj(String mesaj) {
        Toast.makeText(this, mesaj, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
