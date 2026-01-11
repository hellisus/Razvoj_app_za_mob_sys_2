package com.example.razvoj_app_za_mob_sys.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.razvoj_app_za_mob_sys.R;
import com.example.razvoj_app_za_mob_sys.database.TaskDao;
import com.example.razvoj_app_za_mob_sys.models.Task;
import com.example.razvoj_app_za_mob_sys.utils.PreferencesManager;
import com.example.razvoj_app_za_mob_sys.utils.SoundManager;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;

/**
 * Fragment za početni ekran aplikacije
 * Prikazuje informacije o studentu, statistiku i brza podešavanja
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class HomeFragment extends Fragment {
    
    // UI elementi
    private ImageView imgLogo;
    private TextView tvWelcome;
    private TextView tvAppName;
    private TextView tvStudentInfo;
    private TextView tvDescription;
    private TextView tvVolumeLabel;
    private SeekBar seekBarVolume;
    private SwitchMaterial switchNotifications;
    private SwitchMaterial switchSound;
    private TextView tvTotalTasks;
    private TextView tvCompletedTasks;
    private TextView tvPendingTasks;
    
    // Menadžeri
    private PreferencesManager prefsManager;
    private SoundManager soundManager;
    private TaskDao taskDao;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inicijalizuj menadžere
        prefsManager = PreferencesManager.getInstance(requireContext());
        soundManager = SoundManager.getInstance(requireContext());
        taskDao = new TaskDao(requireContext());
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Inicijalizuj UI elemente
        initViews(view);
        
        // Postavi listenere
        setupListeners();
        
        // Učitaj sačuvana podešavanja
        loadSettings();
        
        // Ažuriraj statistiku
        updateStatistics();
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Ažuriraj statistiku svaki put kada se fragment prikaže
        updateStatistics();
    }
    
    /**
     * Inicijalizuje reference ka UI elementima
     */
    private void initViews(View view) {
        imgLogo = view.findViewById(R.id.imgLogo);
        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvAppName = view.findViewById(R.id.tvAppName);
        tvStudentInfo = view.findViewById(R.id.tvStudentInfo);
        tvDescription = view.findViewById(R.id.tvDescription);
        tvVolumeLabel = view.findViewById(R.id.tvVolumeLabel);
        seekBarVolume = view.findViewById(R.id.seekBarVolume);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        switchSound = view.findViewById(R.id.switchSound);
        tvTotalTasks = view.findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = view.findViewById(R.id.tvCompletedTasks);
        tvPendingTasks = view.findViewById(R.id.tvPendingTasks);
    }
    
    /**
     * Postavlja listenere za UI elemente
     */
    private void setupListeners() {
        // OnClickListener za logo
        imgLogo.setOnClickListener(v -> {
            soundManager.playClick();
            Toast.makeText(requireContext(), 
                getString(R.string.student_info), Toast.LENGTH_LONG).show();
        });
        
        // OnLongClickListener za logo
        imgLogo.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        // SeekBar listener za jačinu zvuka
        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Ažuriraj label
                tvVolumeLabel.setText(String.format(getString(R.string.seekbar_volume), progress));
                
                if (fromUser) {
                    // Sačuvaj podešavanje
                    soundManager.setVolume(progress);
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Ne radi ništa
            }
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Reprodukuj zvuk za test
                soundManager.playClick();
            }
        });
        
        // Switch za obaveštenja
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNotificationsEnabled(isChecked);
            soundManager.playClick();
            
            String message = isChecked ? 
                "Obaveštenja uključena" : "Obaveštenja isključena";
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        });
        
        // Switch za zvuk
        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            soundManager.setSoundEnabled(isChecked);
            
            if (isChecked) {
                soundManager.playSuccess();
                Toast.makeText(requireContext(), 
                    "Zvuk uključen", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), 
                    "Zvuk isključen", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Učitava sačuvana podešavanja
     */
    private void loadSettings() {
        // Učitaj jačinu zvuka
        int volume = prefsManager.getVolumeLevel();
        seekBarVolume.setProgress(volume);
        tvVolumeLabel.setText(String.format(getString(R.string.seekbar_volume), volume));
        
        // Učitaj stanje switch-eva
        switchNotifications.setChecked(prefsManager.areNotificationsEnabled());
        switchSound.setChecked(prefsManager.isSoundEnabled());
    }
    
    /**
     * Ažurira statistiku zadataka
     */
    private void updateStatistics() {
        try {
            List<Task> allTasks = taskDao.getAllTasks();
            int total = allTasks.size();
            int completed = 0;
            int pending = 0;
            
            for (Task task : allTasks) {
                if (task.isCompleted()) {
                    completed++;
                } else {
                    pending++;
                }
            }
            
            tvTotalTasks.setText(String.valueOf(total));
            tvCompletedTasks.setText(String.valueOf(completed));
            tvPendingTasks.setText(String.valueOf(pending));
        } catch (Exception e) {
            // Ako nema zadataka, prikaži 0
            tvTotalTasks.setText("0");
            tvCompletedTasks.setText("0");
            tvPendingTasks.setText("0");
        }
    }
}
