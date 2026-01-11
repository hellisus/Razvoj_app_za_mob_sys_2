package com.example.razvoj_app_za_mob_sys;

import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.example.razvoj_app_za_mob_sys.adapters.ViewPagerAdapter;
import com.example.razvoj_app_za_mob_sys.utils.PreferencesManager;
import com.example.razvoj_app_za_mob_sys.utils.SoundManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Glavna aktivnost aplikacije "Lični Organizator"
 * Sadrži TabLayout sa ViewPager2 za navigaciju između fragmenata
 * Implementira sve lifecycle metode
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class MainActivity extends AppCompatActivity {
    
    // Tag za logovanje
    private static final String TAG = "MainActivity";
    
    // UI elementi
    private Toolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    
    // Adapter za ViewPager
    private ViewPagerAdapter viewPagerAdapter;
    
    // Menadžeri
    private PreferencesManager prefsManager;
    private SoundManager soundManager;
    
    // ============== LIFECYCLE METODE ==============
    
    /**
     * onCreate - poziva se kada se aktivnost prvi put kreira
     * Ovde inicijalizujemo UI i podatke
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Aktivnost kreirana");
        
        // Postavi layout
        setContentView(R.layout.activity_main);
        
        // Inicijalizuj menadžere
        prefsManager = PreferencesManager.getInstance(this);
        soundManager = SoundManager.getInstance(this);
        
        // Inicijalizuj UI elemente
        initViews();
        
        // Postavi Toolbar kao ActionBar
        setupToolbar();
        
        // Postavi ViewPager i TabLayout
        setupViewPager();
        
        // Proveri da li je prvo pokretanje
        checkFirstLaunch();
    }
    
    /**
     * onStart - poziva se kada aktivnost postaje vidljiva korisniku
     */
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Aktivnost vidljiva");
    }
    
    /**
     * onResume - poziva se kada aktivnost počinje da komunicira sa korisnikom
     */
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Aktivnost u fokusu");
        
        // Osveži podešavanja zvuka
        soundManager.refreshSettings();
    }
    
    /**
     * onPause - poziva se kada aktivnost prelazi u pozadinu
     */
    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Aktivnost pauzirana");
    }
    
    /**
     * onStop - poziva se kada aktivnost više nije vidljiva
     */
    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: Aktivnost zaustavljena");
    }
    
    /**
     * onRestart - poziva se kada se aktivnost ponovo pokreće
     */
    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart: Aktivnost ponovo pokrenuta");
    }
    
    /**
     * onDestroy - poziva se pre nego što aktivnost bude uništena
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Aktivnost uništena");
        
        // Oslobodi SoundPool resurse
        if (soundManager != null) {
            soundManager.release();
        }
    }
    
    /**
     * onSaveInstanceState - čuva stanje aktivnosti pre rotacije/uništavanja
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.d(TAG, "onSaveInstanceState: Čuvanje stanja");
        
        // Sačuvaj trenutni tab
        outState.putInt("current_tab", viewPager.getCurrentItem());
    }
    
    /**
     * onRestoreInstanceState - vraća sačuvano stanje aktivnosti
     */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Log.d(TAG, "onRestoreInstanceState: Vraćanje stanja");
        
        // Vrati tab
        int currentTab = savedInstanceState.getInt("current_tab", 0);
        viewPager.setCurrentItem(currentTab, false);
    }
    
    // ============== INICIJALIZACIJA ==============
    
    /**
     * Inicijalizuje reference ka UI elementima
     */
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
    }
    
    /**
     * Postavlja Toolbar kao ActionBar
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.title_bar_text);
        }
    }
    
    /**
     * Postavlja ViewPager2 sa TabLayout-om
     */
    private void setupViewPager() {
        // Kreiraj adapter
        viewPagerAdapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(viewPagerAdapter);
        
        // Poveži TabLayout sa ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // Postavi naslov i ikonu za svaki tab
            tab.setText(ViewPagerAdapter.getTabTitle(position));
            tab.setIcon(ViewPagerAdapter.getTabIcon(position));
        }).attach();
        
        // Listener za promenu taba
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                soundManager.playClick();
                Log.d(TAG, "Tab promenjen na: " + ViewPagerAdapter.getTabTitle(position));
            }
        });
    }
    
    /**
     * Proverava da li je ovo prvo pokretanje aplikacije
     */
    private void checkFirstLaunch() {
        if (prefsManager.isFirstLaunch()) {
            // Prikaži dobrodošlicu
            showWelcomeDialog();
            prefsManager.setFirstLaunchComplete();
        }
    }
    
    /**
     * Prikazuje dijalog dobrodošlice
     */
    private void showWelcomeDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.welcome_title)
            .setMessage(R.string.dialog_about_message)
            .setPositiveButton("U redu", null)
            .setIcon(R.drawable.ic_about)
            .show();
    }
    
    // ============== MENIJI ==============
    
    /**
     * Kreira Options Menu
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    
    /**
     * Rukuje klikom na stavke menija
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        soundManager.playClick();
        
        int itemId = item.getItemId();
        
        // Sortiranje
        if (itemId == R.id.menu_sort_date) {
            Toast.makeText(this, "Sortiraj po datumu", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.menu_sort_priority) {
            Toast.makeText(this, "Sortiraj po prioritetu", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.menu_sort_name) {
            Toast.makeText(this, "Sortiraj po nazivu", Toast.LENGTH_SHORT).show();
            return true;
        }
        
        // Ostale stavke
        if (itemId == R.id.menu_settings) {
            // Prebaci na tab Podešavanja
            viewPager.setCurrentItem(3, true);
            return true;
        } else if (itemId == R.id.menu_share) {
            shareApp();
            return true;
        } else if (itemId == R.id.menu_help) {
            showHelpDialog();
            return true;
        } else if (itemId == R.id.menu_about) {
            showAboutDialog();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    /**
     * Deli aplikaciju
     */
    private void shareApp() {
        android.content.Intent shareIntent = new android.content.Intent();
        shareIntent.setAction(android.content.Intent.ACTION_SEND);
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, 
            "Pogledaj aplikaciju Lični Organizator!\n" +
            "Autor: Josip Mihajlović MIT 18/24");
        shareIntent.setType("text/plain");
        startActivity(android.content.Intent.createChooser(shareIntent, "Podeli aplikaciju"));
    }
    
    /**
     * Prikazuje dijalog pomoći
     */
    private void showHelpDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.menu_help)
            .setMessage("Kako koristiti aplikaciju:\n\n" +
                "1. Početna - Pregled statistike i brza podešavanja\n" +
                "2. Zadaci - Lista svih zadataka\n" +
                "3. Dodaj - Kreiranje novog zadatka\n" +
                "4. Podešavanja - Personalizacija aplikacije\n" +
                "5. Dodatno - SMS, Web pregled i orijentacija")
            .setPositiveButton("U redu", null)
            .setIcon(R.drawable.ic_help)
            .show();
    }
    
    /**
     * Prikazuje dijalog o aplikaciji
     */
    private void showAboutDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.dialog_about_title)
            .setMessage(R.string.dialog_about_message)
            .setPositiveButton("U redu", null)
            .setIcon(R.drawable.ic_about)
            .show();
    }
    
    /**
     * Rukuje pritiskom na back dugme
     */
    @Override
    public void onBackPressed() {
        // Ako nismo na početnom tabu, vrati se na početni
        if (viewPager.getCurrentItem() != 0) {
            viewPager.setCurrentItem(0, true);
        } else {
            // Pitaj korisnika da li želi da izađe
            new AlertDialog.Builder(this)
                .setTitle("Izlaz")
                .setMessage("Da li želite da izađete iz aplikacije?")
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                    super.onBackPressed();
                })
                .setNegativeButton(R.string.dialog_no, null)
                .show();
        }
    }
}
