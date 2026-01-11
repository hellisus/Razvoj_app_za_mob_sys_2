package com.example.razvoj_app_za_mob_sys.fragments;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.razvoj_app_za_mob_sys.R;
import com.example.razvoj_app_za_mob_sys.adapters.TaskAdapter;
import com.example.razvoj_app_za_mob_sys.database.TaskDao;
import com.example.razvoj_app_za_mob_sys.models.Task;
import com.example.razvoj_app_za_mob_sys.utils.SoundManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Fragment za prikaz liste zadataka
 * Koristi RecyclerView sa custom adapterom
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class TasksFragment extends Fragment implements TaskAdapter.OnTaskClickListener {
    
    // UI elementi
    private RecyclerView recyclerViewTasks;
    private LinearLayout emptyView;
    private MaterialButton btnAddFirstTask;
    private FloatingActionButton fabAddTask;
    
    // Adapter i podaci
    private TaskAdapter taskAdapter;
    private TaskDao taskDao;
    private SoundManager soundManager;
    
    // Trenutno selektovani zadatak (za Context menu)
    private Task selectedTask;
    private int selectedPosition;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        taskDao = new TaskDao(requireContext());
        soundManager = SoundManager.getInstance(requireContext());
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tasks, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Inicijalizuj UI elemente
        initViews(view);
        
        // Postavi RecyclerView
        setupRecyclerView();
        
        // Postavi listenere
        setupListeners();
        
        // Učitaj zadatke
        loadTasks();
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Osveži listu kad se vrati na fragment
        loadTasks();
    }
    
    /**
     * Inicijalizuje reference ka UI elementima
     */
    private void initViews(View view) {
        recyclerViewTasks = view.findViewById(R.id.recyclerViewTasks);
        emptyView = view.findViewById(R.id.emptyView);
        btnAddFirstTask = view.findViewById(R.id.btnAddFirstTask);
        fabAddTask = view.findViewById(R.id.fabAddTask);
    }
    
    /**
     * Postavlja RecyclerView sa adapterom
     */
    private void setupRecyclerView() {
        // Kreiraj adapter
        taskAdapter = new TaskAdapter(requireContext());
        taskAdapter.setOnTaskClickListener(this);
        
        // Postavi layout manager
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewTasks.setAdapter(taskAdapter);
        
        // Registruj za context menu
        registerForContextMenu(recyclerViewTasks);
    }
    
    /**
     * Postavlja listenere za dugmiće
     */
    private void setupListeners() {
        // FAB za dodavanje zadatka
        fabAddTask.setOnClickListener(v -> {
            soundManager.playClick();
            navigateToAddTask();
        });
        
        // Dugme u praznom prikazu
        btnAddFirstTask.setOnClickListener(v -> {
            soundManager.playClick();
            navigateToAddTask();
        });
    }
    
    /**
     * Učitava zadatke iz baze
     */
    private void loadTasks() {
        List<Task> tasks = taskDao.getAllTasks();
        taskAdapter.setTasks(tasks);
        
        // Prikaži/sakrij prazan prikaz
        if (tasks.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        }
    }
    
    /**
     * Navigira na tab za dodavanje zadatka
     */
    private void navigateToAddTask() {
        // Prebaci na tab "Dodaj" (index 2)
        if (getActivity() != null) {
            androidx.viewpager2.widget.ViewPager2 viewPager = 
                getActivity().findViewById(R.id.viewPager);
            if (viewPager != null) {
                viewPager.setCurrentItem(2, true);
            }
        }
    }
    
    // ============== TaskAdapter.OnTaskClickListener implementacija ==============
    
    @Override
    public void onTaskClick(Task task, int position) {
        soundManager.playClick();
        Toast.makeText(requireContext(), 
            "Klik na: " + task.getTitle(), Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onTaskLongClick(Task task, int position) {
        soundManager.playClick();
        selectedTask = task;
        selectedPosition = position;
        Toast.makeText(requireContext(), 
            getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onTaskCheckChanged(Task task, int position, boolean isChecked) {
        // Ažuriraj zadatak u bazi
        taskDao.markTaskCompleted(task.getId(), isChecked);
        task.setCompleted(isChecked);
        taskAdapter.notifyItemChanged(position);
        
        if (isChecked) {
            soundManager.playSuccess();
            Toast.makeText(requireContext(), 
                "Zadatak završen!", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public void onTaskMenuClick(Task task, int position, View anchor) {
        selectedTask = task;
        selectedPosition = position;
        
        // Prikaži popup meni
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_context_task, popup.getMenu());
        
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.context_mark_done) {
                // Označi kao završeno
                taskDao.markTaskCompleted(task.getId(), true);
                task.setCompleted(true);
                taskAdapter.notifyItemChanged(position);
                soundManager.playSuccess();
                Toast.makeText(requireContext(), 
                    getString(R.string.toast_task_updated), Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.context_edit) {
                // Izmeni zadatak
                Toast.makeText(requireContext(), 
                    "Izmena: " + task.getTitle(), Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.context_delete) {
                // Obriši zadatak sa potvrdom
                showDeleteConfirmDialog(task, position);
                return true;
            } else if (itemId == R.id.context_share) {
                // Podeli zadatak
                shareTask(task);
                return true;
            }
            
            return false;
        });
        
        popup.show();
    }
    
    /**
     * Prikazuje dijalog za potvrdu brisanja
     */
    private void showDeleteConfirmDialog(Task task, int position) {
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                deleteTask(task, position);
            })
            .setNegativeButton(R.string.dialog_no, null)
            .setIcon(R.drawable.ic_delete)
            .show();
    }
    
    /**
     * Briše zadatak i prikazuje Snackbar sa undo opcijom
     */
    private void deleteTask(Task task, int position) {
        // Obriši iz baze
        taskDao.deleteTask(task.getId());
        
        // Ukloni iz adaptera
        taskAdapter.removeTask(position);
        
        soundManager.playDelete();
        
        // Prikaži Snackbar sa undo opcijom
        Snackbar.make(recyclerViewTasks, 
            R.string.snackbar_task_deleted, Snackbar.LENGTH_LONG)
            .setAction(R.string.snackbar_undo, v -> {
                // Vrati zadatak
                long newId = taskDao.insertTask(task);
                task.setId(newId);
                loadTasks();
                soundManager.playSuccess();
            })
            .show();
        
        // Proveri da li je lista prazna
        if (taskAdapter.getItemCount() == 0) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        }
    }
    
    /**
     * Deli zadatak preko intent-a
     */
    private void shareTask(Task task) {
        String shareText = "Zadatak: " + task.getTitle() + "\n" +
                          "Opis: " + task.getDescription() + "\n" +
                          "Prioritet: " + task.getPriorityName() + "\n" +
                          "Status: " + task.getStatusName();
        
        android.content.Intent shareIntent = new android.content.Intent();
        shareIntent.setAction(android.content.Intent.ACTION_SEND);
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareText);
        shareIntent.setType("text/plain");
        startActivity(android.content.Intent.createChooser(shareIntent, "Podeli zadatak"));
    }
}
