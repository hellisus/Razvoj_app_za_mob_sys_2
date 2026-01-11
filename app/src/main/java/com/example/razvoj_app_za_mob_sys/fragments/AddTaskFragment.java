package com.example.razvoj_app_za_mob_sys.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.razvoj_app_za_mob_sys.R;
import com.example.razvoj_app_za_mob_sys.database.TaskDao;
import com.example.razvoj_app_za_mob_sys.models.Task;
import com.example.razvoj_app_za_mob_sys.utils.PreferencesManager;
import com.example.razvoj_app_za_mob_sys.utils.SoundManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Fragment za dodavanje novog zadatka
 * Sadrži sve obavezne UI komponente: EditText, RadioGroup, CheckBox, Spinner, Button
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class AddTaskFragment extends Fragment {
    
    // UI elementi - EditText polja
    private TextInputEditText etTaskTitle;
    private TextInputEditText etTaskDescription;
    private TextInputEditText etPhoneNumber;
    
    // RadioGroup za prioritet
    private RadioGroup rgPriority;
    
    // CheckBox grupa za kategorije
    private CheckBox cbWork;
    private CheckBox cbPersonal;
    private CheckBox cbShopping;
    private CheckBox cbHealth;
    
    // Spinner za status
    private Spinner spinnerStatus;
    
    // Dugmići
    private MaterialButton btnAddTask;
    private MaterialButton btnClear;
    private ImageButton ibtnCamera;
    private ImageButton ibtnMic;
    private ImageButton ibtnLocation;
    
    // Toggle grupa
    private MaterialButtonToggleGroup toggleGroup;
    
    // Menadžeri i DAO
    private TaskDao taskDao;
    private SoundManager soundManager;
    private PreferencesManager prefsManager;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        taskDao = new TaskDao(requireContext());
        soundManager = SoundManager.getInstance(requireContext());
        prefsManager = PreferencesManager.getInstance(requireContext());
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_task, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Inicijalizuj UI elemente
        initViews(view);
        
        // Postavi listenere
        setupListeners();
        
        // Postavi podrazumevane vrednosti
        setDefaults();
    }
    
    /**
     * Inicijalizuje reference ka UI elementima
     */
    private void initViews(View view) {
        // EditText polja
        etTaskTitle = view.findViewById(R.id.etTaskTitle);
        etTaskDescription = view.findViewById(R.id.etTaskDescription);
        etPhoneNumber = view.findViewById(R.id.etPhoneNumber);
        
        // RadioGroup
        rgPriority = view.findViewById(R.id.rgPriority);
        
        // CheckBox grupa
        cbWork = view.findViewById(R.id.cbWork);
        cbPersonal = view.findViewById(R.id.cbPersonal);
        cbShopping = view.findViewById(R.id.cbShopping);
        cbHealth = view.findViewById(R.id.cbHealth);
        
        // Spinner
        spinnerStatus = view.findViewById(R.id.spinnerStatus);
        
        // Dugmići
        btnAddTask = view.findViewById(R.id.btnAddTask);
        btnClear = view.findViewById(R.id.btnClear);
        ibtnCamera = view.findViewById(R.id.ibtnCamera);
        ibtnMic = view.findViewById(R.id.ibtnMic);
        ibtnLocation = view.findViewById(R.id.ibtnLocation);
        
        // Toggle grupa
        toggleGroup = view.findViewById(R.id.toggleGroup);
    }
    
    /**
     * Postavlja listenere za sve UI elemente
     */
    private void setupListeners() {
        // Dugme za dodavanje zadatka
        btnAddTask.setOnClickListener(v -> {
            soundManager.playClick();
            addTask();
        });
        
        // Dugi pritisak na dugme za dodavanje
        btnAddTask.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                "Dugi pritisak: brzo dodavanje", Toast.LENGTH_SHORT).show();
            quickAddTask();
            return true;
        });
        
        // Dugme za brisanje forme
        btnClear.setOnClickListener(v -> {
            soundManager.playClick();
            clearForm();
        });
        
        // Dugi pritisak na dugme za brisanje
        btnClear.setOnLongClickListener(v -> {
            soundManager.playDelete();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        // ImageButton - kamera
        ibtnCamera.setOnClickListener(v -> {
            soundManager.playClick();
            Toast.makeText(requireContext(), 
                "Kamera - dodaj sliku", Toast.LENGTH_SHORT).show();
        });
        
        ibtnCamera.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        // ImageButton - mikrofon
        ibtnMic.setOnClickListener(v -> {
            soundManager.playClick();
            Toast.makeText(requireContext(), 
                "Mikrofon - glasovna beleška", Toast.LENGTH_SHORT).show();
        });
        
        ibtnMic.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        // ImageButton - lokacija
        ibtnLocation.setOnClickListener(v -> {
            soundManager.playClick();
            Toast.makeText(requireContext(), 
                "Lokacija - dodaj mesto", Toast.LENGTH_SHORT).show();
        });
        
        ibtnLocation.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        // RadioGroup listener
        rgPriority.setOnCheckedChangeListener((group, checkedId) -> {
            soundManager.playClick();
        });
        
        // CheckBox listeneri
        View.OnClickListener checkboxListener = v -> soundManager.playClick();
        cbWork.setOnClickListener(checkboxListener);
        cbPersonal.setOnClickListener(checkboxListener);
        cbShopping.setOnClickListener(checkboxListener);
        cbHealth.setOnClickListener(checkboxListener);
        
        // Toggle grupa listener
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                soundManager.playClick();
            }
        });
    }
    
    /**
     * Postavlja podrazumevane vrednosti iz podešavanja
     */
    private void setDefaults() {
        // Postavi podrazumevani prioritet
        int defaultPriority = prefsManager.getDefaultPriority();
        switch (defaultPriority) {
            case 0:
                rgPriority.check(R.id.rbLow);
                break;
            case 1:
                rgPriority.check(R.id.rbMedium);
                break;
            case 2:
                rgPriority.check(R.id.rbHigh);
                break;
        }
        
        // Selektuj prvo toggle dugme
        toggleGroup.check(R.id.btnToggleActive);
    }
    
    /**
     * Dodaje novi zadatak u bazu
     */
    private void addTask() {
        // Validacija
        String title = etTaskTitle.getText() != null ? 
            etTaskTitle.getText().toString().trim() : "";
        String description = etTaskDescription.getText() != null ? 
            etTaskDescription.getText().toString().trim() : "";
        String phone = etPhoneNumber.getText() != null ? 
            etPhoneNumber.getText().toString().trim() : "";
        
        if (title.isEmpty()) {
            etTaskTitle.setError("Unesite naziv zadatka");
            soundManager.playError();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_fill_fields), Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Kreiraj zadatak
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setPhoneNumber(phone);
        
        // Postavi prioritet
        int priority = getPriority();
        task.setPriority(priority);
        
        // Postavi kategoriju (prva označena)
        long categoryId = getCategoryId();
        task.setCategoryId(categoryId);
        
        // Postavi status iz spinnera
        int status = spinnerStatus.getSelectedItemPosition();
        task.setStatus(status);
        
        // Proveri da li je označen kao završen
        if (toggleGroup.getCheckedButtonId() == R.id.btnToggleCompleted) {
            task.setCompleted(true);
        }
        
        // Sačuvaj u bazi
        long id = taskDao.insertTask(task);
        
        if (id != -1) {
            soundManager.playSuccess();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_task_added), Toast.LENGTH_SHORT).show();
            
            // Očisti formu
            clearForm();
            
            // Prebaci na tab sa zadacima
            navigateToTasks();
        } else {
            soundManager.playError();
            Toast.makeText(requireContext(), 
                "Greška pri dodavanju zadatka", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Brzo dodaje zadatak samo sa nazivom
     */
    private void quickAddTask() {
        String title = etTaskTitle.getText() != null ? 
            etTaskTitle.getText().toString().trim() : "";
        
        if (title.isEmpty()) {
            etTaskTitle.setError("Unesite naziv zadatka");
            soundManager.playError();
            return;
        }
        
        Task task = new Task(title, "", prefsManager.getDefaultPriority());
        long id = taskDao.insertTask(task);
        
        if (id != -1) {
            soundManager.playSuccess();
            Toast.makeText(requireContext(), 
                "Zadatak brzo dodat!", Toast.LENGTH_SHORT).show();
            clearForm();
        }
    }
    
    /**
     * Vraća selektovani prioritet
     */
    private int getPriority() {
        int checkedId = rgPriority.getCheckedRadioButtonId();
        if (checkedId == R.id.rbLow) return 0;
        if (checkedId == R.id.rbMedium) return 1;
        if (checkedId == R.id.rbHigh) return 2;
        return 0;
    }
    
    /**
     * Vraća ID prve označene kategorije
     */
    private long getCategoryId() {
        if (cbWork.isChecked()) return 1;
        if (cbPersonal.isChecked()) return 2;
        if (cbShopping.isChecked()) return 3;
        if (cbHealth.isChecked()) return 4;
        return 1; // Default: Posao
    }
    
    /**
     * Briše sve podatke iz forme
     */
    private void clearForm() {
        etTaskTitle.setText("");
        etTaskDescription.setText("");
        etPhoneNumber.setText("");
        etTaskTitle.setError(null);
        
        // Reset prioriteta
        setDefaults();
        
        // Odčekiraj sve checkbox-ove
        cbWork.setChecked(false);
        cbPersonal.setChecked(false);
        cbShopping.setChecked(false);
        cbHealth.setChecked(false);
        
        // Reset spinnera
        spinnerStatus.setSelection(0);
        
        Toast.makeText(requireContext(), 
            "Forma očišćena", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Navigira na tab sa zadacima
     */
    private void navigateToTasks() {
        if (getActivity() != null) {
            androidx.viewpager2.widget.ViewPager2 viewPager = 
                getActivity().findViewById(R.id.viewPager);
            if (viewPager != null) {
                viewPager.setCurrentItem(1, true);
            }
        }
    }
}
