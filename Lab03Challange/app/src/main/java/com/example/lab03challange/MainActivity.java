package com.example.lab03challange;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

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

        EditText editText = findViewById(R.id.editText);
        Button button = findViewById(R.id.button);
        TextView textView = findViewById(R.id.textView);
        Switch switchConfirmare = findViewById(R.id.switchConfirmare);

        // Butonul e dezactivat la inceput si urmeaza starea Switch-ului
        button.setEnabled(false);
        switchConfirmare.setOnCheckedChangeListener((buttonView, isChecked) -> button.setEnabled(isChecked));

        button.setOnClickListener(v -> {
            String text = editText.getText().toString().trim();
            if (text.isEmpty()) {
                editText.setError(getString(R.string.eroare_gol));
                editText.requestFocus();   // mesajul erorii se vede doar cand campul are focus
                return;
            }
            textView.setText(text);
            Toast.makeText(this, R.string.text_schimbat, Toast.LENGTH_SHORT).show();
        });
    }
}
