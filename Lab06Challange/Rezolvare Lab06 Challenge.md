# Rezolvare Lab 06 Challenge (proiectul `Lab06Challange`)

Pachetul proiectului: `com.example.lab06challange`. **La examen, schimbi prima linie `package ...` cu pachetul proiectului tău.**

## Cerințele
1. Proiect cu minSdk 27.
2. Navigation Drawer cu 2 opțiuni.
3. Fragment 1: EditText + buton → Toast „Ați scris: [text]”.
4. După Toast, fragmentul se închide (`popBackStack`) și textul ajunge în activitate (`setFragmentResult`).
5. Fragment 2: TextView care afișează textul primit prin `setArguments`.

## Fluxul
```
MainActivity (Toolbar ☰ + DrawerLayout + FrameLayout fragment_container)
  ☰ → „Scrie text”    → replace(Fragment1)
        Fragment1: [Trimite] → Toast → setFragmentResult("cheieText") → popBackStack()
  MainActivity: setFragmentResultListener("cheieText") → textPrimit = text
  ☰ → „Afiseaza text” → Fragment2 + setArguments(textPrimit) → TextView
```

## Fișierele, pe scurt
| Fișier | Cum îl creezi |
|---|---|
| `res/menu/drawer_menu.xml` | click dreapta pe `res` → New → Android Resource File → Resource type: **Menu** |
| `res/values/strings.xml` | există deja |
| `res/values/themes.xml` | există deja (verifici `NoActionBar`) |
| `res/layout/activity_main.xml` | există deja; înlocuiești tot |
| `Fragment1.java` + `fragment_1.xml` | click dreapta pe pachet → New → Fragment → **Fragment (Blank)** → Name: `Fragment1` |
| `Fragment2.java` + `fragment_2.xml` | la fel, Name: `Fragment2` |
| `MainActivity.java` | există deja; înlocuiești tot |

> La fiecare fișier: **Ctrl + A**, șterge tot și lipește codul de mai jos.

---

## Cerința 1 – Proiectul
**New Project → Empty Views Activity → Language: Java → Minimum SDK: API 27.**

## Cerința 2 – Navigation Drawer

### 2a. `res/values/strings.xml`
```xml
<resources>
    <string name="app_name">Lab06Challange</string>
    <string name="scrie_text">Scrie text</string>
    <string name="afiseaza_text">Afiseaza text</string>
    <string name="navigation_drawer_open">Deschide meniul</string>
    <string name="navigation_drawer_close">Închide meniul</string>
</resources>
```
`app_name` trebuie să rămână, pentru că îl folosește manifestul. Valoarea lui e numele proiectului tău.

### 2b. `res/menu/drawer_menu.xml`
Click dreapta pe `res` → New → Android Resource File → File name: `drawer_menu` → Resource type: **Menu** → OK. **Nu** îl crea în `values`, că nu merge.
```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">

    <item
        android:id="@+id/nav_fragment1"
        android:title="@string/scrie_text" />
    <item
        android:id="@+id/nav_fragment2"
        android:title="@string/afiseaza_text" />
</menu>
```

### 2c. `res/values/themes.xml`: tema trebuie să fie `NoActionBar`
Verifică linia cu `parent=`. Trebuie să se termine în `.NoActionBar`, altfel ai două bare și aplicația crapă la `setSupportActionBar`:
```xml
<style name="Base.Theme.Lab06Challange" parent="Theme.Material3.DayNight.NoActionBar">
```

### 2d. `res/layout/activity_main.xml`
Ctrl + A, lipești și apoi verifici în tab-ul **Code**. Rădăcina nu se poate schimba prin drag and drop.
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.drawerlayout.widget.DrawerLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/drawer_layout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fitsSystemWindows="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="?attr/colorPrimary"
            android:theme="@style/ThemeOverlay.AppCompat.Dark.ActionBar" />

        <FrameLayout
            android:id="@+id/fragment_container"
            android:layout_width="match_parent"
            android:layout_height="match_parent" />
    </LinearLayout>

    <com.google.android.material.navigation.NavigationView
        android:id="@+id/nav_view"
        android:layout_width="wrap_content"
        android:layout_height="match_parent"
        android:layout_gravity="start"
        app:menu="@menu/drawer_menu" />
</androidx.drawerlayout.widget.DrawerLayout>
```
| Element | Rol |
|---|---|
| `DrawerLayout` | rădăcina; permite meniul care glisează din stânga |
| `Toolbar` | bara de sus, unde apare ☰ |
| `FrameLayout fragment_container` | „locul gol” unde se pun fragmentele |
| `NavigationView` + `app:menu` | meniul lateral, cu opțiunile din `drawer_menu.xml` |

## Cerința 3 – Fragment 1 (EditText + buton + Toast)

### 3a. `res/layout/fragment_1.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".Fragment1">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="16dp">

        <EditText
            android:id="@+id/etText"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Scrie ceva"
            android:inputType="text" />

        <Button
            android:id="@+id/btnTrimite"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Trimite" />
    </LinearLayout>
</FrameLayout>
```

### 3b + 4. `Fragment1.java` (include și cerința 4)
```java
package com.example.lab06challange;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class Fragment1 extends Fragment {

    public Fragment1() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_1, container, false);

        EditText etText = view.findViewById(R.id.etText);       // în fragment: view.findViewById
        Button btnTrimite = view.findViewById(R.id.btnTrimite);

        btnTrimite.setOnClickListener(v -> {
            String text = etText.getText().toString();

            // Cerința 3: Toast
            Toast.makeText(requireContext(), "Ați scris: " + text, Toast.LENGTH_SHORT).show();

            // Cerința 4: trimit textul la activitate și închid fragmentul
            Bundle rezultat = new Bundle();
            rezultat.putString("TEXT", text);
            getParentFragmentManager().setFragmentResult("cheieText", rezultat);
            getParentFragmentManager().popBackStack();
        });

        return view;
    }
}
```

## Cerința 5 – Fragment 2 (TextView cu textul primit prin `setArguments`)

### 5a. `res/layout/fragment_2.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".Fragment2">

    <TextView
        android:id="@+id/tvText"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="16dp"
        android:textSize="20sp"
        android:text="Niciun text primit" />
</FrameLayout>
```

### 5b. `Fragment2.java`
```java
package com.example.lab06challange;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class Fragment2 extends Fragment {

    public Fragment2() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_2, container, false);

        TextView tvText = view.findViewById(R.id.tvText);

        // citesc textul pus de MainActivity cu setArguments
        if (getArguments() != null) {
            String text = getArguments().getString("TEXT");
            if (text != null && !text.isEmpty()) {
                tvText.setText(text);
            }
        }

        return view;
    }
}
```

## `MainActivity.java`: varianta finală (cerințele 2, 4 și 5)
```java
package com.example.lab06challange;

import android.os.Bundle;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private String textPrimit = "";        // textul venit din Fragment1

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ---- Cerința 2: Toolbar + butonul ☰ ----
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);                       // Toolbar-ul devine bara de sus

        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);            // ☰ deschide/închide sertarul
        toggle.syncState();                                // desenează iconița ☰

        // ---- Cerința 2: click pe opțiunile din meniu ----
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_fragment1) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new Fragment1())
                        .addToBackStack(null)
                        .commit();
            } else if (item.getItemId() == R.id.nav_fragment2) {
                // Cerința 5: trimit textul în Fragment2 prin setArguments
                Fragment2 fragment2 = new Fragment2();
                Bundle argumente = new Bundle();
                argumente.putString("TEXT", textPrimit);
                fragment2.setArguments(argumente);

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment2)
                        .addToBackStack(null)
                        .commit();
            }
            drawerLayout.closeDrawer(GravityCompat.START);  // închid sertarul
            return true;
        });

        // ---- Cerința 4: primesc textul din Fragment1 ----
        getSupportFragmentManager().setFragmentResultListener("cheieText", this,
                (requestKey, bundle) -> textPrimit = bundle.getString("TEXT"));
    }
}
```
> Blocul `ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), ...)` din șablon **se șterge**. Layout-ul nu mai are `R.id.main`, deci aplicația ar crăpa.

---

## Cheile care trebuie să fie identice
| Cheie | Unde se pune | Unde se citește |
|---|---|---|
| `"cheieText"` | `Fragment1`: `setFragmentResult("cheieText", ...)` | `MainActivity`: `setFragmentResultListener("cheieText", ...)` |
| `"TEXT"` (rezultat) | `Fragment1`: `rezultat.putString("TEXT", ...)` | `MainActivity`: `bundle.getString("TEXT")` |
| `"TEXT"` (argumente) | `MainActivity`: `argumente.putString("TEXT", ...)` | `Fragment2`: `getArguments().getString("TEXT")` |

## Testul final
1. **Run** → apare bara cu ☰.
2. ☰ → **Afiseaza text** → „Niciun text primit”.
3. ☰ → **Scrie text** → scrii „salut” → **Trimite** → Toast „Ați scris: salut”, iar fragmentul se închide.
4. ☰ → **Afiseaza text** → apare „salut”.

## Erori întâlnite și rezolvări
| Problemă | Rezolvare |
|---|---|
| `drawer_menu.xml` fără Design și `<menu>` roșu | era în `values`; îl recreezi cu Resource type **Menu** (folderul `res/menu`) |
| `Toolbar` roșu sau `setSupportActionBar` nu acceptă argumentul | importul corect: `androidx.appcompat.widget.Toolbar`, **nu** `android.widget.Toolbar` |
| Crash la pornire, `R.id.main` | ștergi blocul `ViewCompat...` din șablon |
| Crash: „already has an action bar” | tema → `...NoActionBar` |
| `R` roșu peste tot | ștergi importuri ca `import static android.os.Build...R;` sau `...InspectionCompanion`; apoi Build → Rebuild Project. **Nu** apăsa Alt + Enter pe `R` |
| `NavigationView` / `GravityCompat` roșii | Alt + Enter → Import class |

## Ce schimbi la examen
1. Linia `package ...` din fiecare fișier Java → pachetul tău.
2. `app_name` din `strings.xml` → numele proiectului tău.
3. Numele temei din `themes.xml` rămâne cel generat; schimbi doar `parent` dacă nu e `NoActionBar`.
4. Dacă se cer mai multe opțiuni: încă un `<item>` în `drawer_menu.xml` și încă un `else if` în listener.
