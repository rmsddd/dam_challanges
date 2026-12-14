package com.example.lab12challange;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import java.util.ArrayList;
import java.util.List;

public class BazaDate extends SQLiteOpenHelper {

    private static final String NUME_BAZA = "ceasuri.db";
    private static final int VERSIUNE = 1;

    public BazaDate(Context context) {
        super(context, NUME_BAZA, null, VERSIUNE);
    }

    // Se apeleaza o singura data, cand baza de date nu exista inca
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE ceasuri (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "marca TEXT, " +
                "pret INTEGER, " +
                "esteSmart INTEGER, " +          // SQLite nu are boolean: 0 sau 1
                "tip TEXT, " +
                "dataCumpararii TEXT)");
    }

    // Se apeleaza cand cresti VERSIUNE (ai schimbat structura tabelei)
    @Override
    public void onUpgrade(SQLiteDatabase db, int versiuneVeche, int versiuneNoua) {
        db.execSQL("DROP TABLE IF EXISTS ceasuri");
        onCreate(db);
    }

    // 1. Inserarea unui obiect
    public void insereaza(Ceas ceas) {
        ContentValues valori = new ContentValues();
        valori.put("marca", ceas.getMarca());
        valori.put("pret", ceas.getPret());
        valori.put("esteSmart", ceas.isEsteSmart() ? 1 : 0);
        valori.put("tip", ceas.getTip());
        valori.put("dataCumpararii", ceas.getDataCumpararii());
        getWritableDatabase().insertOrThrow("ceasuri", null, valori);
    }

    // 2. Toate inregistrarile
    public List<Ceas> toate() {
        return selecteaza("SELECT * FROM ceasuri");
    }

    // 3. Egalitate cu un String
    public List<Ceas> dupaMarca(String marca) {
        return selecteaza("SELECT * FROM ceasuri WHERE marca = ?", marca);
    }

    // 4. Interval de valori intregi (BETWEEN include si capetele)
    public List<Ceas> dupaInterval(int minim, int maxim) {
        return selecteaza("SELECT * FROM ceasuri WHERE pret BETWEEN ? AND ?",
                String.valueOf(minim), String.valueOf(maxim));
    }

    // 5. Stergere dupa prag; returneaza cate randuri a sters
    public int stergeMaiMari(int prag) {
        return getWritableDatabase().delete("ceasuri", "pret > ?", new String[]{String.valueOf(prag)});
    }

    public int stergeMaiMici(int prag) {
        return getWritableDatabase().delete("ceasuri", "pret < ?", new String[]{String.valueOf(prag)});
    }

    // 6. Pret + 1 pentru marcile care incep cu litera primita; returneaza cate randuri a modificat
    public int incrementeazaPret(String litera) {
        try (SQLiteStatement comanda = getWritableDatabase().compileStatement(
                "UPDATE ceasuri SET pret = pret + 1 WHERE marca LIKE ?")) {
            comanda.bindString(1, litera + "%");   // "C%" = incepe cu C
            return comanda.executeUpdateDelete();
        }
    }

    // Ruleaza un SELECT si transforma fiecare rand intr-un obiect Ceas
    private List<Ceas> selecteaza(String sql, String... parametri) {
        List<Ceas> ceasuri = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, parametri)) {
            while (cursor.moveToNext()) {
                ceasuri.add(new Ceas(
                        cursor.getString(cursor.getColumnIndexOrThrow("marca")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("pret")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("esteSmart")) == 1,
                        cursor.getString(cursor.getColumnIndexOrThrow("tip")),
                        cursor.getString(cursor.getColumnIndexOrThrow("dataCumpararii"))));
            }
        }
        return ceasuri;
    }
}
