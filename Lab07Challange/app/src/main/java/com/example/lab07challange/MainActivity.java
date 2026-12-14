package com.example.lab07challange;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String URL_TEXT = "https://jsonplaceholder.typicode.com/todos/1";
    private static final String URL_IMAGINE = "https://picsum.photos/400";   // imagine aleatoare

    // 2 fire de executie: textul si imaginea se descarca in paralel
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    // Trimite rezultatele pe firul principal, singurul care poate modifica interfata
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView textView;
    private ImageView imageView;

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

        textView = findViewById(R.id.textView);
        imageView = findViewById(R.id.imageView);
        Button button = findViewById(R.id.button);

        button.setOnClickListener(v -> {
            textView.setText(R.string.se_incarca);
            incarcaText();
            incarcaImagine();
        });
    }

    private void incarcaText() {
        executor.execute(() -> {                                  // in FUNDAL
            try {
                String text = descarcaText(URL_TEXT);
                handler.post(() -> textView.setText(text));       // pe firul PRINCIPAL
            } catch (IOException e) {
                handler.post(() -> textView.setText(R.string.eroare_text));
            }
        });
    }

    private void incarcaImagine() {
        executor.execute(() -> {
            try {
                Bitmap imagine = descarcaImagine(URL_IMAGINE);
                handler.post(() -> imageView.setImageBitmap(imagine));
            } catch (IOException e) {
                handler.post(() -> Toast.makeText(this, R.string.eroare_imagine, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private String descarcaText(String adresa) throws IOException {
        HttpURLConnection conexiune = deschide(adresa);
        // try (...) inchide automat reader-ul la final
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

    private Bitmap descarcaImagine(String adresa) throws IOException {
        HttpURLConnection conexiune = deschide(adresa);
        try (InputStream stream = conexiune.getInputStream()) {
            Bitmap imagine = BitmapFactory.decodeStream(stream);
            if (imagine == null) {
                throw new IOException("Raspunsul nu este o imagine");
            }
            return imagine;
        } finally {
            conexiune.disconnect();
        }
    }

    private HttpURLConnection deschide(String adresa) throws IOException {
        HttpURLConnection conexiune = (HttpURLConnection) new URL(adresa).openConnection();
        conexiune.setConnectTimeout(10000);   // 10 secunde
        conexiune.setReadTimeout(10000);
        return conexiune;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();   // opreste firele cand activitatea se inchide
    }
}
