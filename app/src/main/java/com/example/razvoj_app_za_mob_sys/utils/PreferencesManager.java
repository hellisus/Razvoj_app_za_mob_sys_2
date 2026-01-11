package com.example.razvoj_app_za_mob_sys.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Menadžer za SharedPreferences
 * Čuva i učitava podešavanja aplikacije
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class PreferencesManager {
    
    // Naziv SharedPreferences fajla
    private static final String PREF_NAME = "licni_organizator_prefs";
    
    // Ključevi za podešavanja
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_SOUND = "sound_enabled";
    private static final String KEY_VOLUME = "volume_level";
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_DEFAULT_PRIORITY = "default_priority";
    private static final String KEY_FIRST_LAUNCH = "first_launch";
    
    // SharedPreferences instanca
    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    
    // Singleton instanca
    private static PreferencesManager instance;
    
    /**
     * Privatni konstruktor
     * @param context kontekst aplikacije
     */
    private PreferencesManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }
    
    /**
     * Vraća singleton instancu
     * @param context kontekst aplikacije
     * @return PreferencesManager instanca
     */
    public static synchronized PreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferencesManager(context.getApplicationContext());
        }
        return instance;
    }
    
    // ============== TAMNA TEMA ==============
    
    /**
     * Proverava da li je tamna tema uključena
     * @return true ako je tamna tema uključena
     */
    public boolean isDarkModeEnabled() {
        return preferences.getBoolean(KEY_DARK_MODE, false);
    }
    
    /**
     * Postavlja tamnu temu
     * @param enabled true za uključivanje
     */
    public void setDarkModeEnabled(boolean enabled) {
        editor.putBoolean(KEY_DARK_MODE, enabled);
        editor.apply();
    }
    
    // ============== OBAVEŠTENJA ==============
    
    /**
     * Proverava da li su obaveštenja uključena
     * @return true ako su obaveštenja uključena
     */
    public boolean areNotificationsEnabled() {
        return preferences.getBoolean(KEY_NOTIFICATIONS, true);
    }
    
    /**
     * Uključuje/isključuje obaveštenja
     * @param enabled true za uključivanje
     */
    public void setNotificationsEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIFICATIONS, enabled);
        editor.apply();
    }
    
    // ============== ZVUK ==============
    
    /**
     * Proverava da li je zvuk uključen
     * @return true ako je zvuk uključen
     */
    public boolean isSoundEnabled() {
        return preferences.getBoolean(KEY_SOUND, true);
    }
    
    /**
     * Uključuje/isključuje zvuk
     * @param enabled true za uključivanje
     */
    public void setSoundEnabled(boolean enabled) {
        editor.putBoolean(KEY_SOUND, enabled);
        editor.apply();
    }
    
    /**
     * Vraća nivo jačine zvuka (0-100)
     * @return nivo jačine
     */
    public int getVolumeLevel() {
        return preferences.getInt(KEY_VOLUME, 50);
    }
    
    /**
     * Postavlja nivo jačine zvuka
     * @param level nivo (0-100)
     */
    public void setVolumeLevel(int level) {
        editor.putInt(KEY_VOLUME, Math.max(0, Math.min(100, level)));
        editor.apply();
    }
    
    // ============== VELIČINA FONTA ==============
    
    /**
     * Vraća indeks veličine fonta (0=mali, 1=srednji, 2=veliki)
     * @return indeks veličine
     */
    public int getFontSizeIndex() {
        return preferences.getInt(KEY_FONT_SIZE, 1);
    }
    
    /**
     * Postavlja veličinu fonta
     * @param index indeks (0-2)
     */
    public void setFontSizeIndex(int index) {
        editor.putInt(KEY_FONT_SIZE, Math.max(0, Math.min(2, index)));
        editor.apply();
    }
    
    /**
     * Vraća faktor skaliranja fonta
     * @return faktor (0.85, 1.0, ili 1.15)
     */
    public float getFontScale() {
        switch (getFontSizeIndex()) {
            case 0: return 0.85f;
            case 2: return 1.15f;
            default: return 1.0f;
        }
    }
    
    // ============== JEZIK ==============
    
    /**
     * Vraća indeks jezika (0=srpski, 1=engleski)
     * @return indeks jezika
     */
    public int getLanguageIndex() {
        return preferences.getInt(KEY_LANGUAGE, 0);
    }
    
    /**
     * Postavlja jezik
     * @param index indeks (0 ili 1)
     */
    public void setLanguageIndex(int index) {
        editor.putInt(KEY_LANGUAGE, Math.max(0, Math.min(1, index)));
        editor.apply();
    }
    
    // ============== PODRAZUMEVANI PRIORITET ==============
    
    /**
     * Vraća podrazumevani prioritet (0=nizak, 1=srednji, 2=visok)
     * @return prioritet
     */
    public int getDefaultPriority() {
        return preferences.getInt(KEY_DEFAULT_PRIORITY, 0);
    }
    
    /**
     * Postavlja podrazumevani prioritet
     * @param priority prioritet (0-2)
     */
    public void setDefaultPriority(int priority) {
        editor.putInt(KEY_DEFAULT_PRIORITY, Math.max(0, Math.min(2, priority)));
        editor.apply();
    }
    
    // ============== PRVO POKRETANJE ==============
    
    /**
     * Proverava da li je ovo prvo pokretanje aplikacije
     * @return true ako je prvo pokretanje
     */
    public boolean isFirstLaunch() {
        return preferences.getBoolean(KEY_FIRST_LAUNCH, true);
    }
    
    /**
     * Označava da je aplikacija pokrenuta
     */
    public void setFirstLaunchComplete() {
        editor.putBoolean(KEY_FIRST_LAUNCH, false);
        editor.apply();
    }
    
    // ============== RESETOVANJE ==============
    
    /**
     * Resetuje sva podešavanja na podrazumevane vrednosti
     */
    public void resetToDefaults() {
        editor.clear();
        editor.apply();
    }
    
    /**
     * Čuva sva pending promene
     */
    public void commit() {
        editor.commit();
    }
}
