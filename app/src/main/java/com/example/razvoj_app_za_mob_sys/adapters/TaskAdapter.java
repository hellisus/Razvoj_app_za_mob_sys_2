package com.example.razvoj_app_za_mob_sys.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.razvoj_app_za_mob_sys.R;
import com.example.razvoj_app_za_mob_sys.models.Task;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter za prikaz liste zadataka
 * Implementira ViewBinding pattern i custom click listenere
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    
    // Lista zadataka
    private List<Task> taskList;
    
    // Kontekst aplikacije
    private Context context;
    
    // Listener za klikove na stavke
    private OnTaskClickListener clickListener;
    
    // Format za datum
    private SimpleDateFormat dateFormat;
    
    // Boje za prioritete
    private int[] priorityColors;
    
    /**
     * Interfejs za klikove na zadatke
     */
    public interface OnTaskClickListener {
        void onTaskClick(Task task, int position);
        void onTaskLongClick(Task task, int position);
        void onTaskCheckChanged(Task task, int position, boolean isChecked);
        void onTaskMenuClick(Task task, int position, View anchor);
    }
    
    /**
     * Konstruktor adaptera
     * @param context kontekst aplikacije
     */
    public TaskAdapter(Context context) {
        this.context = context;
        this.taskList = new ArrayList<>();
        this.dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        
        // Inicijalizuj boje prioriteta
        this.priorityColors = new int[]{
            context.getResources().getColor(R.color.priority_low, null),
            context.getResources().getColor(R.color.priority_medium, null),
            context.getResources().getColor(R.color.priority_high, null)
        };
    }
    
    /**
     * Postavlja listener za klikove
     * @param listener listener objekat
     */
    public void setOnTaskClickListener(OnTaskClickListener listener) {
        this.clickListener = listener;
    }
    
    /**
     * Postavlja novu listu zadataka
     * @param tasks lista zadataka
     */
    public void setTasks(List<Task> tasks) {
        this.taskList = tasks != null ? tasks : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    /**
     * Dodaje novi zadatak na početak liste
     * @param task novi zadatak
     */
    public void addTask(Task task) {
        taskList.add(0, task);
        notifyItemInserted(0);
    }
    
    /**
     * Ažurira zadatak na poziciji
     * @param position pozicija
     * @param task ažurirani zadatak
     */
    public void updateTask(int position, Task task) {
        if (position >= 0 && position < taskList.size()) {
            taskList.set(position, task);
            notifyItemChanged(position);
        }
    }
    
    /**
     * Uklanja zadatak sa pozicije
     * @param position pozicija zadatka
     * @return uklonjeni zadatak
     */
    public Task removeTask(int position) {
        if (position >= 0 && position < taskList.size()) {
            Task removed = taskList.remove(position);
            notifyItemRemoved(position);
            return removed;
        }
        return null;
    }
    
    /**
     * Vraća zadatak na poziciji
     * @param position pozicija
     * @return zadatak ili null
     */
    public Task getTask(int position) {
        if (position >= 0 && position < taskList.size()) {
            return taskList.get(position);
        }
        return null;
    }
    
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflatiraj layout za stavku
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.bind(task, position);
    }
    
    @Override
    public int getItemCount() {
        return taskList.size();
    }
    
    /**
     * ViewHolder klasa za jedan zadatak
     */
    class TaskViewHolder extends RecyclerView.ViewHolder {
        
        // UI elementi
        MaterialCardView cardTask;
        View viewPriorityIndicator;
        CheckBox cbTaskCompleted;
        TextView tvTaskTitle;
        TextView tvTaskDescription;
        TextView tvTaskPriority;
        TextView tvTaskStatus;
        TextView tvTaskDate;
        ImageButton btnTaskMenu;
        
        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            
            // Pronađi sve UI elemente
            cardTask = itemView.findViewById(R.id.cardTask);
            viewPriorityIndicator = itemView.findViewById(R.id.viewPriorityIndicator);
            cbTaskCompleted = itemView.findViewById(R.id.cbTaskCompleted);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvTaskDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvTaskPriority = itemView.findViewById(R.id.tvTaskPriority);
            tvTaskStatus = itemView.findViewById(R.id.tvTaskStatus);
            tvTaskDate = itemView.findViewById(R.id.tvTaskDate);
            btnTaskMenu = itemView.findViewById(R.id.btnTaskMenu);
        }
        
        /**
         * Povezuje podatke zadatka sa UI elementima
         * @param task zadatak
         * @param position pozicija u listi
         */
        void bind(Task task, int position) {
            // Postavi naslov
            tvTaskTitle.setText(task.getTitle());
            
            // Postavi opis (ako postoji)
            if (task.getDescription() != null && !task.getDescription().isEmpty()) {
                tvTaskDescription.setText(task.getDescription());
                tvTaskDescription.setVisibility(View.VISIBLE);
            } else {
                tvTaskDescription.setVisibility(View.GONE);
            }
            
            // Postavi prioritet
            tvTaskPriority.setText(task.getPriorityName());
            int priorityColor = priorityColors[Math.min(task.getPriority(), 2)];
            tvTaskPriority.getBackground().setTint(priorityColor);
            viewPriorityIndicator.setBackgroundColor(priorityColor);
            
            // Postavi status
            tvTaskStatus.setText(task.getStatusName());
            
            // Postavi datum
            tvTaskDate.setText(dateFormat.format(new Date(task.getCreatedAt())));
            
            // Postavi checkbox
            cbTaskCompleted.setOnCheckedChangeListener(null); // Ukloni stari listener
            cbTaskCompleted.setChecked(task.isCompleted());
            
            // Stilizuj završene zadatke
            if (task.isCompleted()) {
                tvTaskTitle.setPaintFlags(tvTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTaskTitle.setAlpha(0.6f);
                cardTask.setAlpha(0.8f);
            } else {
                tvTaskTitle.setPaintFlags(tvTaskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTaskTitle.setAlpha(1.0f);
                cardTask.setAlpha(1.0f);
            }
            
            // Postavi listener za checkbox
            cbTaskCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (clickListener != null) {
                    clickListener.onTaskCheckChanged(task, getAdapterPosition(), isChecked);
                }
            });
            
            // OnClickListener - kratak klik
            cardTask.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onTaskClick(task, getAdapterPosition());
                }
            });
            
            // OnLongClickListener - dugi pritisak
            cardTask.setOnLongClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onTaskLongClick(task, getAdapterPosition());
                }
                return true;
            });
            
            // Meni dugme
            btnTaskMenu.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onTaskMenuClick(task, getAdapterPosition(), v);
                }
            });
        }
    }
}
