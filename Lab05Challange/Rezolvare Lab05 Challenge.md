# Rezolvare Lab 05 Challenge (proiectul `Lab05Challange`)

Aplicație cu obiectul **Ceas**:
1. adaugi ceasuri dintr-un formular (cu DatePicker);
2. le vezi într-un ListView;
3. click pe un rând → detalii;
4. long click → dialog → ștergere.

## Fluxul
```
MainActivity                                   AddActivity
[ Adaugă ]  ── launcher.launch(intent) ──►    formular + DatePicker
ListView  ◄── setResult("CEAS") + finish() ──  [ Salvează ]
   │ click         → startActivity("CEAS") ──► DetaliiActivity (TextView)
   │ long click    → AlertDialog → remove + notifyDataSetChanged
```

## Fișierele proiectului
| Fișier | Ce conține |
|---|---|
| `Ceas.java` | clasa cu 5 atribute + Parcelable |
| `MainActivity.java` + `activity_main.xml` | buton „Adaugă”, ListView, launcher, click, long click |
| `AddActivity.java` + `activity_add.xml` | formularul, construiește `Ceas` și îl trimite înapoi |
| `DetaliiActivity.java` + `activity_detailii.xml` | afișează ceasul într-un TextView |
| `AndroidManifest.xml` | toate cele 3 activități declarate |

---

## Cerința 1 – Proiectul
**New Project → Empty Views Activity → Java → Minimum SDK API 27.**

## Cerința 2 – Clasa `Ceas`
Atributele cerute: `String`, `int`, `boolean`, unul cu valori dintr-o mulțime finită și o dată.
```java
private String marca;           // String
private int pret;               // int
private boolean esteSmart;      // boolean
private String tip;             // mulțime finită: "Analogic" / "Digital"
private String dataCumpararii;  // data, ex. "15/11/2026"
```
Restul se generează:
1. **Alt + Insert** → Constructor (toate câmpurile), Constructor (Select None), Getter and Setter, toString().
2. `implements Parcelable` → **Alt + Enter → Add Parcelable Implementation**.
3. Verifici booleanul: `readByte() != 0` și `writeByte((byte) (esteSmart ? 1 : 0))`. **Nu** `readBoolean`, care cere API 29.
4. Ordinea din `writeToParcel` = ordinea din `Ceas(Parcel in)`.

## Cerința 3 – Formularul (`activity_add.xml`)
Un **View pentru fiecare atribut**, plus DatePicker și butonul de salvare:

| Atribut | View | id |
|---|---|---|
| marca | EditText (Plain Text) | `etMarca` |
| pret | EditText (Number) | `etPret` |
| tip | RadioGroup cu 2 RadioButton | `rgTip`, `rbAnalogic`, `rbDigital` |
| esteSmart | CheckBox | `cbSmart` |
| dataCumpararii | DatePicker | `dpData` |
| – | Button „Salvează” | `btnSalveaza` |

DatePicker-ul **nu e în Palette** în versiunea mea de Android Studio, deci se scrie în **Code**, în interiorul LinearLayout-ului:
```xml
<DatePicker
    android:id="@+id/dpData"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:datePickerMode="spinner"
    android:calendarViewShown="false" />
```
`spinner` = 3 roți mici (zi/lună/an), în loc de calendarul mare.

## Cerința 4 – Obiectul trimis înapoi și adăugat în listă

**`AddActivity.java`**, în `onCreate`:
```java
EditText etMarca = findViewById(R.id.etMarca);
EditText etPret = findViewById(R.id.etPret);
CheckBox cbSmart = findViewById(R.id.cbSmart);
RadioGroup rgTip = findViewById(R.id.rgTip);
DatePicker dpData = findViewById(R.id.dpData);
Button btnSalveaza = findViewById(R.id.btnSalveaza);

btnSalveaza.setOnClickListener(v -> {
    String marca = etMarca.getText().toString().trim();
    String pretText = etPret.getText().toString().trim();
    if (marca.isEmpty() || pretText.isEmpty()) {
        Toast.makeText(this, "Completează marca și prețul", Toast.LENGTH_SHORT).show();
        return;
    }

    int pret = Integer.parseInt(pretText);
    boolean esteSmart = cbSmart.isChecked();
    String tip = (rgTip.getCheckedRadioButtonId() == R.id.rbDigital) ? "Digital" : "Analogic";
    String data = dpData.getDayOfMonth() + "/" + (dpData.getMonth() + 1) + "/" + dpData.getYear(); // luna pornește de la 0

    Ceas ceas = new Ceas(marca, pret, esteSmart, tip, data);

    Intent rezultat = new Intent();
    rezultat.putExtra("CEAS", ceas);      // obiectul intră în Bundle-ul Intent-ului (Parcelable)
    setResult(RESULT_OK, rezultat);
    finish();
});
```

**`MainActivity.java`**: câmpuri (în clasă, nu în `onCreate`):
```java
private final ArrayList<Ceas> ceasuri = new ArrayList<>();   // lista de obiecte
private ArrayAdapter<Ceas> adapter;

private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Ceas ceas = result.getData().getParcelableExtra("CEAS");
                if (ceas != null) {
                    ceasuri.add(ceas);                 // adaug în listă
                    adapter.notifyDataSetChanged();    // actualizez ListView-ul
                    Toast.makeText(this, "Adăugat: " + ceas, Toast.LENGTH_LONG).show();
                }
            }
        });
```
în `onCreate`:
```java
Button btnAdauga = findViewById(R.id.btnAdauga);
btnAdauga.setOnClickListener(v ->
        launcher.launch(new Intent(MainActivity.this, AddActivity.class)));
```

## Cerința 5 – ListView cu `toString()`

**`activity_main.xml`**:
- LinearLayout vertical cu 4 constrângeri și mărimea `0dp × 0dp` (ocupă tot ecranul);
- în el: `btnAdauga` și ListView `lvCeasuri` (Palette → **Legacy → ListView**), cu `match_parent × match_parent`.

**`MainActivity.java`**, în `onCreate`:
```java
ListView lvCeasuri = findViewById(R.id.lvCeasuri);
adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ceasuri);
lvCeasuri.setAdapter(adapter);
```
**Adaptorul** e „ospătarul” dintre listă (date) și ListView (ecran). Pentru fiecare rând ia `ceasuri.get(i).toString()`.

## Cerința 6 – Click → activitate nouă cu obiectul într-un TextView

**`MainActivity.java`**, în `onCreate`:
```java
lvCeasuri.setOnItemClickListener((parent, view, position, id) -> {
    Intent intent = new Intent(MainActivity.this, DetaliiActivity.class);
    intent.putExtra("CEAS", ceasuri.get(position));   // position = rândul apăsat
    startActivity(intent);                            // fără rezultat
});
```
**`DetaliiActivity.java`**, în `onCreate`:
```java
TextView tvCeas = findViewById(R.id.tvCeas);
Ceas ceas = getIntent().getParcelableExtra("CEAS");
if (ceas != null) {
    tvCeas.setText(ceas.toString());
}
```

## Cerința 7 – Long click → dialog → ștergere
**`MainActivity.java`**, în `onCreate`. Importul e `androidx.appcompat.app.AlertDialog`.
```java
lvCeasuri.setOnItemLongClickListener((parent, view, position, id) -> {
    new AlertDialog.Builder(this)
            .setTitle("Ștergere")
            .setMessage("Sigur vrei să ștergi elementul?")
            .setPositiveButton("Da", (dialog, which) -> {
                ceasuri.remove(position);
                adapter.notifyDataSetChanged();
            })
            .setNegativeButton("Nu", null)
            .show();
    return true;   // altfel se declanșează și click-ul simplu
});
```

---

## Greșelile pe care le-am avut (și cum le-am rezolvat)
| Problemă | Cauză | Rezolvare |
|---|---|---|
| DatePicker nu apare în Palette | lipsește în versiunea de Android Studio | scris direct în XML |
| „Date” din căutare nu e DatePicker | e un EditText cu `inputType="date"` | DatePicker-ul din XML |
| TextView în loc de câmp pentru marcă | TextView doar afișează | Plain Text (EditText) |
| Buton în afara LinearLayout | tras pe ecran, nu în Component Tree | mutat peste `LinearLayout` în Component Tree |
| Click pe rând → aplicația se închide | manifestul avea `.DetailiiActivity`, clasa era `DetaliiActivity` (`ActivityNotFoundException`) | același nume în manifest + **Run** din nou |
| Butoane prea înalte | `\n` în textele din `strings.xml` | șters `\n` |
| LinearLayout `499dp × 764dp` | mărimi fixe din drag | `0dp` cu constrângeri sau `match_parent` |

**Cum găsești cauza unui crash:** Logcat → caută `FATAL EXCEPTION` → citește tipul erorii și linia albastră cu fișierul tău.

## Ce schimbi pentru alt obiect (la test)
1. `Ceas` → numele obiectului (Ctrl + R în fiecare fișier).
2. Atributele și View-urile lor (tabelul de la cerința 3).
3. În `new Ceas(...)`, parametrii în aceeași ordine ca în constructor.
4. Cheia `"CEAS"` poate rămâne, dar trebuie să fie **identică** la `putExtra` și la `getParcelableExtra`.

## Mai rămas (opțional)
- `strings.xml`: `salveaza` și `adauga` mai au `\n` la final.
- `activity_detailii.xml`: `tools:context=".DetaliiActivity"`. Nu afectează rularea.
