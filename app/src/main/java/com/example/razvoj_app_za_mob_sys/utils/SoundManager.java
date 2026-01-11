package com.example.razvoj_app_za_mob_sys.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.Log;

/**
 * Menadžer za zvučne efekte
 * Koristi sistemske zvukove i MediaPlayer za reprodukciju
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class SoundManager {
    
    // Tag za logovanje
    private static final String TAG = "SoundManager";
    
    // Context
    private Context context;
    
    // AudioManager za kontrolu zvuka
    private AudioManager audioManager;
    
    // Vibrator za vibraciju
    private Vibrator vibrator;
    
    // Jačina zvuka (0-100)
    private int volume = 50;
    
    // Da li je zvuk uključen
    private boolean soundEnabled = true;
    
    // Singleton instanca
    private static SoundManager instance;
    
    // PreferencesManager referenca
    private PreferencesManager prefsManager;
    
    /**
     * Privatni konstruktor
     * @param context kontekst aplikacije
     */
    private SoundManager(Context context) {
        this.context = context.getApplicationContext();
        
        // Inicijalizuj PreferencesManager
        prefsManager = PreferencesManager.getInstance(context);
        
        // Učitaj podešavanja
        soundEnabled = prefsManager.isSoundEnabled();
        volume = prefsManager.getVolumeLevel();
        
        // Inicijalizuj AudioManager
        audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        
        // Inicijalizuj Vibrator
        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        
        Log.d(TAG, "SoundManager inicijalizovan - zvuk: " + soundEnabled + ", volume: " + volume);
    }
    
    /**
     * Vraća singleton instancu
     * @param context kontekst aplikacije
     * @return SoundManager instanca
     */
    public static synchronized SoundManager getInstance(Context context) {
        if (instance == null) {
            instance = new SoundManager(context.getApplicationContext());
        }
        return instance;
    }
    
    /**
     * Reprodukuje zvuk koristeći Uri
     */
    private void playSound(Uri soundUri) {
        if (!soundEnabled || soundUri == null) {
            Log.d(TAG, "Zvuk preskočen - enabled: " + soundEnabled);
            return;
        }
        
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(context, soundUri);
            
            // Postavi audio attributes
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                mediaPlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                );
            } else {
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_NOTIFICATION);
            }
            
            // Postavi jačinu (0.0 - 1.0)
            float vol = volume / 100f;
            mediaPlayer.setVolume(vol, vol);
            
            mediaPlayer.setOnCompletionListener(mp -> {
                mp.release();
                Log.d(TAG, "MediaPlayer oslobođen");
            });
            
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                Log.d(TAG, "Zvuk pokrenut");
            });
            
            mediaPlayer.prepareAsync();
            
        } catch (Exception e) {
            Log.e(TAG, "Greška pri reprodukciji zvuka: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Reprodukuje zvuk uspeha - sistemski zvuk obaveštenja
     */
    public void playSuccess() {
        Log.d(TAG, "playSuccess() pozvan");
        
        if (!soundEnabled) {
            Log.d(TAG, "Zvuk isključen");
            return;
        }
        
        try {
            // Koristi sistemski zvuk obaveštenja
            Uri notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (notificationUri != null) {
                playSound(notificationUri);
            } else {
                // Fallback na Settings zvuk
                playSound(Settings.System.DEFAULT_NOTIFICATION_URI);
            }
        } catch (Exception e) {
            Log.e(TAG, "playSuccess greška: " + e.getMessage());
        }
        
        // Kratka vibracija
        vibrate(100);
    }
    
    /**
     * Reprodukuje zvuk greške - sistemski zvuk alarma (kratak)
     */
    public void playError() {
        Log.d(TAG, "playError() pozvan");
        
        if (!soundEnabled) return;
        
        try {
            // Koristi sistemski zvuk alarma
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            playSound(alarmUri);
        } catch (Exception e) {
            Log.e(TAG, "playError greška: " + e.getMessage());
        }
        
        // Dve kratke vibracije
        vibratePattern(new long[]{0, 100, 100, 100});
    }
    
    /**
     * Reprodukuje zvuk klika - koristi AudioManager playSoundEffect
     */
    public void playClick() {
        Log.d(TAG, "playClick() pozvan");
        
        if (!soundEnabled) return;
        
        try {
            // Koristi sistemski klik zvuk
            if (audioManager != null) {
                float vol = volume / 100f;
                audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, vol);
                Log.d(TAG, "Klik zvuk reprodukovan");
            }
        } catch (Exception e) {
            Log.e(TAG, "playClick greška: " + e.getMessage());
        }
        
        // Vrlo kratka vibracija
        vibrate(30);
    }
    
    /**
     * Reprodukuje zvuk brisanja
     */
    public void playDelete() {
        Log.d(TAG, "playDelete() pozvan");
        
        if (!soundEnabled) return;
        
        try {
            // Koristi sistemski zvuk
            Uri ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            if (ringtoneUri == null) {
                ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            playSound(ringtoneUri);
        } catch (Exception e) {
            Log.e(TAG, "playDelete greška: " + e.getMessage());
        }
        
        // Vibracija
        vibrate(150);
    }
    
    /**
     * Reprodukuje zvuk obaveštenja
     */
    public void playNotification() {
        Log.d(TAG, "playNotification() pozvan");
        
        if (!soundEnabled) return;
        
        try {
            Uri notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            playSound(notificationUri);
        } catch (Exception e) {
            Log.e(TAG, "playNotification greška: " + e.getMessage());
        }
        
        // Kratka vibracija
        vibrate(100);
    }
    
    /**
     * Vibrira uređaj
     * @param durationMs trajanje u milisekundama
     */
    private void vibrate(long durationMs) {
        if (vibrator == null || !vibrator.hasVibrator()) {
            Log.d(TAG, "Vibrator nije dostupan");
            return;
        }
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(durationMs);
            }
            Log.d(TAG, "Vibracija: " + durationMs + "ms");
        } catch (Exception e) {
            Log.e(TAG, "Greška pri vibraciji: " + e.getMessage());
        }
    }
    
    /**
     * Vibrira sa patternom
     * @param pattern pattern vibracije
     */
    private void vibratePattern(long[] pattern) {
        if (vibrator == null || !vibrator.hasVibrator()) return;
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                vibrator.vibrate(pattern, -1);
            }
        } catch (Exception e) {
            Log.e(TAG, "Greška pri vibraciji: " + e.getMessage());
        }
    }
    
    /**
     * Uključuje/isključuje zvuk
     * @param enabled true za uključivanje
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        prefsManager.setSoundEnabled(enabled);
        Log.d(TAG, "Zvuk " + (enabled ? "uključen" : "isključen"));
    }
    
    /**
     * Proverava da li je zvuk uključen
     * @return true ako je zvuk uključen
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    /**
     * Postavlja jačinu zvuka
     * @param volumePercent jačina (0-100)
     */
    public void setVolume(int volumePercent) {
        this.volume = Math.max(0, Math.min(100, volumePercent));
        prefsManager.setVolumeLevel(this.volume);
        Log.d(TAG, "Jačina zvuka: " + this.volume);
    }
    
    /**
     * Vraća jačinu zvuka u procentima
     * @return jačina (0-100)
     */
    public int getVolume() {
        return volume;
    }
    
    /**
     * Osvežava podešavanja iz PreferencesManager-a
     */
    public void refreshSettings() {
        soundEnabled = prefsManager.isSoundEnabled();
        volume = prefsManager.getVolumeLevel();
        Log.d(TAG, "Podešavanja osvežena - zvuk: " + soundEnabled + ", volume: " + volume);
    }
    
    /**
     * Oslobađa resurse
     */
    public void release() {
        Log.d(TAG, "SoundManager oslobođen");
    }
}
