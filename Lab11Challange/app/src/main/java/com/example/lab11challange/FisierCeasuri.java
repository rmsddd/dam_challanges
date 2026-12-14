package com.example.lab11challange;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// Tot lucrul cu fisierul e aici. Fiecare linie din fisier = un ceas in format JSON.
public class FisierCeasuri {

    private static final String NUME_FISIER = "ceasuri.txt";

    // ADAUGA un ceas la finalul fisierului (MODE_APPEND pastreaza ce era deja)
    public static void adauga(Context context, Ceas ceas) throws IOException {
        try (FileOutputStream out = context.openFileOutput(NUME_FISIER, Context.MODE_APPEND)) {
            out.write(inLinie(ceas).getBytes(StandardCharsets.UTF_8));
        }
    }

    // RESCRIE tot fisierul (MODE_PRIVATE sterge continutul vechi): dupa editare sau stergere
    public static void salveazaTot(Context context, List<Ceas> ceasuri) throws IOException {
        StringBuilder text = new StringBuilder();
        for (Ceas ceas : ceasuri) {
            text.append(inLinie(ceas));
        }
        try (FileOutputStream out = context.openFileOutput(NUME_FISIER, Context.MODE_PRIVATE)) {
            out.write(text.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    // CITESTE toate ceasurile
    public static List<Ceas> citeste(Context context) throws IOException {
        List<Ceas> ceasuri = new ArrayList<>();
        if (!context.getFileStreamPath(NUME_FISIER).exists()) {
            return ceasuri;   // prima pornire: fisierul nu exista inca
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.openFileInput(NUME_FISIER), StandardCharsets.UTF_8))) {
            String linie;
            while ((linie = reader.readLine()) != null) {
                ceasuri.add(dinLinie(linie));
            }
        }
        return ceasuri;
    }

    private static String inLinie(Ceas ceas) throws IOException {
        try {
            JSONObject obiect = new JSONObject();
            obiect.put("marca", ceas.getMarca());
            obiect.put("pret", ceas.getPret());
            obiect.put("esteSmart", ceas.isEsteSmart());
            obiect.put("tip", ceas.getTip());
            obiect.put("dataCumpararii", ceas.getDataCumpararii());
            return obiect + "\n";
        } catch (JSONException e) {
            throw new IOException(e);
        }
    }

    private static Ceas dinLinie(String linie) throws IOException {
        try {
            JSONObject obiect = new JSONObject(linie);
            return new Ceas(
                    obiect.getString("marca"),
                    obiect.getInt("pret"),
                    obiect.getBoolean("esteSmart"),
                    obiect.getString("tip"),
                    obiect.getString("dataCumpararii"));
        } catch (JSONException e) {
            throw new IOException(e);
        }
    }
}
