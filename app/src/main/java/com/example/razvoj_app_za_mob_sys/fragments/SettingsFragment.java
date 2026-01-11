package com.example.razvoj_app_za_mob_sys.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.razvoj_app_za_mob_sys.R;
import com.example.razvoj_app_za_mob_sys.utils.PreferencesManager;
import com.example.razvoj_app_za_mob_sys.utils.SoundManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

/**
 * Fragment za podešavanja aplikacije
 * Koristi SharedPreferences za čuvanje podešavanja
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class SettingsFragment extends Fragment {
    
    // UI elementi
    private SwitchMaterial switchDarkMode;
    private SwitchMaterial switchNotifications;
    private SwitchMaterial switchSound;
    private Spinner spinnerFontSize;
    private Spinner spinnerLanguage;
    private Spinner spinnerDefaultPriority;
    private SeekBar seekBarVolume;
    private TextView tvVolumeLabel;
    private MaterialButton btnSaveSettings;
    private MaterialButton btnResetSettings;
    
    // Menadžeri
    private PreferencesManager prefsManager;
    private SoundManager soundManager;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefsManager = PreferencesManager.getInstance(requireContext());
        soundManager = SoundManager.getInstance(requireContext());
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Inicijalizuj UI elemente
        initViews(view);
        
        // Učitaj sačuvana podešavanja
        loadSettings();
        
        // Postavi listenere
        setupListeners();
    }
    
    /**
     * Inicijalizuje reference ka UI elementima
     */
    private void initViews(View view) {
        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        switchSound = view.findViewById(R.id.switchSound);
        spinnerFontSize = view.findViewById(R.id.spinnerFontSize);
        spinnerLanguage = view.findViewById(R.id.spinnerLanguage);
        spinnerDefaultPriority = view.findViewById(R.id.spinnerDefaultPriority);
        seekBarVolume = view.findViewById(R.id.seekBarVolume);
        tvVolumeLabel = view.findViewById(R.id.tvVolumeLabel);
        btnSaveSettings = view.findViewById(R.id.btnSaveSettings);
        btnResetSettings = view.findViewById(R.id.btnResetSettings);
    }
    
    /**
     * Učitava sačuvana podešavanja iz SharedPreferences
     */
    private void loadSettings() {
        // Učitaj switch vrednosti
        switchDarkMode.setChecked(prefsManager.isDarkModeEnabled());
        switchNotifications.setChecked(prefsManager.areNotificationsEnabled());
        switchSound.setChecked(prefsManager.isSoundEnabled());
        
        // Učitaj spinner vrednosti
        spinnerFontSize.setSelection(prefsManager.getFontSizeIndex());
        spinnerLanguage.setSelection(prefsManager.getLanguageIndex());
        spinnerDefaultPriority.setSelection(prefsManager.getDefaultPriority());
        
        // Učitaj jačinu zvuka
        int volume = prefsManager.getVolumeLevel();
        seekBarVolume.setProgress(volume);
        tvVolumeLabel.setText("Jačina zvuka: " + volume + "%");
    }
    
    /**
     * Postavlja listenere za sve UI elemente
     */
    private void setupListeners() {
        // Switch za tamnu temu
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            soundManager.playClick();
            // Primeni temu odmah
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
        
        // Switch za obaveštenja
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            soundManager.playClick();
        });
        
        // Switch za zvuk
        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                soundManager.setSoundEnabled(true);
                soundManager.playSuccess();
            } else {
                soundManager.setSoundEnabled(false);
            }
        });
        
        // SeekBar za jačinu zvuka
        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvVolumeLabel.setText("Jačina zvuka: " + progress + "%");
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                soundManager.setVolume(seekBar.getProgress());
                soundManager.playClick();
            }
        });
        
        // Dugme za čuvanje podešavanja
        btnSaveSettings.setOnClickListener(v -> {
            soundManager.playClick();
            saveSettings();
        });
        
        // Dugi pritisak
        btnSaveSettings.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        // Dugme za resetovanje
        btnResetSettings.setOnClickListener(v -> {
            soundManager.playClick();
            showResetConfirmDialog();
        });
        
        // Dugi pritisak na reset
        btnResetSettings.setOnLongClickListener(v -> {
            soundManager.playDelete();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
    }
    
    /**
     * Čuva sva podešavanja u SharedPreferences
     */
    private void saveSettings() {
        // Sačuvaj switch vrednosti
        prefsManager.setDarkModeEnabled(switchDarkMode.isChecked());
        prefsManager.setNotificationsEnabled(switchNotifications.isChecked());
        prefsManager.setSoundEnabled(switchSound.isChecked());
        
        // Sačuvaj spinner vrednosti
        prefsManager.setFontSizeIndex(spinnerFontSize.getSelectedItemPosition());
        prefsManager.setLanguageIndex(spinnerLanguage.getSelectedItemPosition());
        prefsManager.setDefaultPriority(spinnerDefaultPriority.getSelectedItemPosition());
        
        // Sačuvaj jačinu zvuka
        prefsManager.setVolumeLevel(seekBarVolume.getProgress());
        
        // Osveži SoundManager
        soundManager.refreshSettings();
        
        soundManager.playSuccess();
        Toast.makeText(requireContext(), 
            getString(R.string.toast_settings_saved), Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Prikazuje dijalog za potvrdu resetovanja
     */
    private void showResetConfirmDialog() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Resetovanje podešavanja")
            .setMessage("Da li ste sigurni da želite da resetujete sva podešavanja na podrazumevane vrednosti?")
            .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                resetSettings();
            })
            .setNegativeButton(R.string.dialog_no, null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show();
    }
    
    /**
     * Resetuje sva podešavanja na podrazumevane vrednosti
     */
    private void resetSettings() {
        prefsManager.resetToDefaults();
        
        // Osveži UI
        loadSettings();
        
        // Resetuj temu
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        
        soundManager.refreshSettings();
        soundManager.playDelete();
        Toast.makeText(requireContext(), 
            "Podešavanja resetovana", Toast.LENGTH_SHORT).show();
    }
}
