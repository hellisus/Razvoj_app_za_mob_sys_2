package com.example.razvoj_app_za_mob_sys.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.razvoj_app_za_mob_sys.models.Category;
import com.example.razvoj_app_za_mob_sys.models.Task;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) klasa za CRUD operacije nad zadacima i kategorijama
 * Pruža sve metode za rad sa bazom podataka
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class TaskDao {
    
    // Tag za logovanje
    private static final String TAG = "TaskDao";
    
    // Referenca na DatabaseHelper
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;
    
    /**
     * Konstruktor - inicijalizuje DatabaseHelper
     * @param context kontekst aplikacije
     */
    public TaskDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }
    
    /**
     * Otvara konekciju ka bazi podataka za pisanje
     */
    public void open() {
        database = dbHelper.getWritableDatabase();
    }
    
    /**
     * Zatvara konekciju ka bazi podataka
     */
    public void close() {
        dbHelper.close();
    }
    
    // ================== CRUD OPERACIJE ZA ZADATKE ==================
    
    /**
     * CREATE - Ubacuje novi zadatak u bazu
     * @param task zadatak za ubacivanje
     * @return ID novog zadatka ili -1 ako je greška
     */
    public long insertTask(Task task) {
        Log.d(TAG, "insertTask: Ubacivanje zadatka - " + task.getTitle());
        
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TASK_TITLE, task.getTitle());
        values.put(DatabaseHelper.COLUMN_TASK_DESCRIPTION, task.getDescription());
        values.put(DatabaseHelper.COLUMN_TASK_PRIORITY, task.getPriority());
        values.put(DatabaseHelper.COLUMN_TASK_CATEGORY_ID, task.getCategoryId());
        values.put(DatabaseHelper.COLUMN_TASK_STATUS, task.getStatus());
        values.put(DatabaseHelper.COLUMN_TASK_IS_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(DatabaseHelper.COLUMN_TASK_CREATED_AT, task.getCreatedAt());
        values.put(DatabaseHelper.COLUMN_TASK_PHONE, task.getPhoneNumber());
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(DatabaseHelper.TABLE_TASKS, null, values);
        
        if (id != -1) {
            task.setId(id);
            Log.d(TAG, "insertTask: Zadatak uspešno ubačen sa ID: " + id);
        } else {
            Log.e(TAG, "insertTask: Greška pri ubacivanju zadatka");
        }
        
        return id;
    }
    
    /**
     * READ - Vraća zadatak po ID-u
     * @param id ID zadatka
     * @return Task objekat ili null ako nije pronađen
     */
    public Task getTaskById(long id) {
        Log.d(TAG, "getTaskById: Traženje zadatka sa ID: " + id);
        
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_TASKS,
            null,
            DatabaseHelper.COLUMN_TASK_ID + " = ?",
            new String[]{String.valueOf(id)},
            null, null, null
        );
        
        Task task = null;
        if (cursor.moveToFirst()) {
            task = cursorToTask(cursor);
        }
        cursor.close();
        
        return task;
    }
    
    /**
     * READ - Vraća sve zadatke iz baze
     * @return lista svih zadataka
     */
    public List<Task> getAllTasks() {
        Log.d(TAG, "getAllTasks: Učitavanje svih zadataka");
        
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        // Sortiraj po datumu kreiranja (najnoviji prvi)
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_TASKS,
            null, null, null, null, null,
            DatabaseHelper.COLUMN_TASK_CREATED_AT + " DESC"
        );
        
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor));
        }
        cursor.close();
        
        Log.d(TAG, "getAllTasks: Učitano " + tasks.size() + " zadataka");
        return tasks;
    }
    
    /**
     * READ - Vraća nezavršene zadatke
     * @return lista nezavršenih zadataka
     */
    public List<Task> getPendingTasks() {
        Log.d(TAG, "getPendingTasks: Učitavanje nezavršenih zadataka");
        
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_TASKS,
            null,
            DatabaseHelper.COLUMN_TASK_IS_COMPLETED + " = 0",
            null, null, null,
            DatabaseHelper.COLUMN_TASK_PRIORITY + " DESC, " + 
            DatabaseHelper.COLUMN_TASK_CREATED_AT + " DESC"
        );
        
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor));
        }
        cursor.close();
        
        return tasks;
    }
    
    /**
     * READ - Vraća zadatke po prioritetu
     * @param priority prioritet (0, 1, 2)
     * @return lista zadataka sa datim prioritetom
     */
    public List<Task> getTasksByPriority(int priority) {
        Log.d(TAG, "getTasksByPriority: Prioritet = " + priority);
        
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_TASKS,
            null,
            DatabaseHelper.COLUMN_TASK_PRIORITY + " = ?",
            new String[]{String.valueOf(priority)},
            null, null,
            DatabaseHelper.COLUMN_TASK_CREATED_AT + " DESC"
        );
        
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor));
        }
        cursor.close();
        
        return tasks;
    }
    
    /**
     * READ - Vraća zadatke po kategoriji
     * @param categoryId ID kategorije
     * @return lista zadataka u datoj kategoriji
     */
    public List<Task> getTasksByCategory(long categoryId) {
        Log.d(TAG, "getTasksByCategory: Kategorija ID = " + categoryId);
        
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_TASKS,
            null,
            DatabaseHelper.COLUMN_TASK_CATEGORY_ID + " = ?",
            new String[]{String.valueOf(categoryId)},
            null, null,
            DatabaseHelper.COLUMN_TASK_CREATED_AT + " DESC"
        );
        
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor));
        }
        cursor.close();
        
        return tasks;
    }
    
    /**
     * UPDATE - Ažurira postojeći zadatak
     * @param task zadatak sa novim podacima
     * @return broj ažuriranih redova (1 ako je uspešno)
     */
    public int updateTask(Task task) {
        Log.d(TAG, "updateTask: Ažuriranje zadatka ID: " + task.getId());
        
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TASK_TITLE, task.getTitle());
        values.put(DatabaseHelper.COLUMN_TASK_DESCRIPTION, task.getDescription());
        values.put(DatabaseHelper.COLUMN_TASK_PRIORITY, task.getPriority());
        values.put(DatabaseHelper.COLUMN_TASK_CATEGORY_ID, task.getCategoryId());
        values.put(DatabaseHelper.COLUMN_TASK_STATUS, task.getStatus());
        values.put(DatabaseHelper.COLUMN_TASK_IS_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(DatabaseHelper.COLUMN_TASK_COMPLETED_AT, task.getCompletedAt());
        values.put(DatabaseHelper.COLUMN_TASK_PHONE, task.getPhoneNumber());
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = db.update(
            DatabaseHelper.TABLE_TASKS,
            values,
            DatabaseHelper.COLUMN_TASK_ID + " = ?",
            new String[]{String.valueOf(task.getId())}
        );
        
        Log.d(TAG, "updateTask: Ažurirano " + rowsAffected + " redova");
        return rowsAffected;
    }
    
    /**
     * UPDATE - Označava zadatak kao završen
     * @param taskId ID zadatka
     * @param completed da li je završen
     * @return broj ažuriranih redova
     */
    public int markTaskCompleted(long taskId, boolean completed) {
        Log.d(TAG, "markTaskCompleted: ID=" + taskId + ", completed=" + completed);
        
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TASK_IS_COMPLETED, completed ? 1 : 0);
        values.put(DatabaseHelper.COLUMN_TASK_STATUS, completed ? 2 : 1);
        if (completed) {
            values.put(DatabaseHelper.COLUMN_TASK_COMPLETED_AT, System.currentTimeMillis());
        }
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.update(
            DatabaseHelper.TABLE_TASKS,
            values,
            DatabaseHelper.COLUMN_TASK_ID + " = ?",
            new String[]{String.valueOf(taskId)}
        );
    }
    
    /**
     * DELETE - Briše zadatak iz baze
     * @param taskId ID zadatka za brisanje
     * @return broj obrisanih redova (1 ako je uspešno)
     */
    public int deleteTask(long taskId) {
        Log.d(TAG, "deleteTask: Brisanje zadatka ID: " + taskId);
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = db.delete(
            DatabaseHelper.TABLE_TASKS,
            DatabaseHelper.COLUMN_TASK_ID + " = ?",
            new String[]{String.valueOf(taskId)}
        );
        
        Log.d(TAG, "deleteTask: Obrisano " + rowsDeleted + " redova");
        return rowsDeleted;
    }
    
    /**
     * DELETE - Briše sve završene zadatke
     * @return broj obrisanih zadataka
     */
    public int deleteCompletedTasks() {
        Log.d(TAG, "deleteCompletedTasks: Brisanje svih završenih zadataka");
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
            DatabaseHelper.TABLE_TASKS,
            DatabaseHelper.COLUMN_TASK_IS_COMPLETED + " = 1",
            null
        );
    }
    
    // ================== CRUD OPERACIJE ZA KATEGORIJE ==================
    
    /**
     * CREATE - Ubacuje novu kategoriju
     * @param category kategorija za ubacivanje
     * @return ID nove kategorije
     */
    public long insertCategory(Category category) {
        Log.d(TAG, "insertCategory: " + category.getName());
        
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CATEGORY_NAME, category.getName());
        values.put(DatabaseHelper.COLUMN_CATEGORY_COLOR, category.getColor());
        values.put(DatabaseHelper.COLUMN_CATEGORY_ICON, category.getIconName());
        values.put(DatabaseHelper.COLUMN_CATEGORY_IS_ACTIVE, category.isActive() ? 1 : 0);
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(DatabaseHelper.TABLE_CATEGORIES, null, values);
        category.setId(id);
        
        return id;
    }
    
    /**
     * READ - Vraća sve kategorije
     * @return lista svih kategorija
     */
    public List<Category> getAllCategories() {
        Log.d(TAG, "getAllCategories: Učitavanje svih kategorija");
        
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_CATEGORIES,
            null, null, null, null, null,
            DatabaseHelper.COLUMN_CATEGORY_NAME + " ASC"
        );
        
        while (cursor.moveToNext()) {
            categories.add(cursorToCategory(cursor));
        }
        cursor.close();
        
        return categories;
    }
    
    /**
     * READ - Vraća kategoriju po ID-u
     * @param id ID kategorije
     * @return Category objekat ili null
     */
    public Category getCategoryById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_CATEGORIES,
            null,
            DatabaseHelper.COLUMN_CATEGORY_ID + " = ?",
            new String[]{String.valueOf(id)},
            null, null, null
        );
        
        Category category = null;
        if (cursor.moveToFirst()) {
            category = cursorToCategory(cursor);
        }
        cursor.close();
        
        return category;
    }
    
    /**
     * UPDATE - Ažurira kategoriju
     * @param category kategorija sa novim podacima
     * @return broj ažuriranih redova
     */
    public int updateCategory(Category category) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CATEGORY_NAME, category.getName());
        values.put(DatabaseHelper.COLUMN_CATEGORY_COLOR, category.getColor());
        values.put(DatabaseHelper.COLUMN_CATEGORY_ICON, category.getIconName());
        values.put(DatabaseHelper.COLUMN_CATEGORY_IS_ACTIVE, category.isActive() ? 1 : 0);
        
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.update(
            DatabaseHelper.TABLE_CATEGORIES,
            values,
            DatabaseHelper.COLUMN_CATEGORY_ID + " = ?",
            new String[]{String.valueOf(category.getId())}
        );
    }
    
    /**
     * DELETE - Briše kategoriju
     * @param categoryId ID kategorije
     * @return broj obrisanih redova
     */
    public int deleteCategory(long categoryId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
            DatabaseHelper.TABLE_CATEGORIES,
            DatabaseHelper.COLUMN_CATEGORY_ID + " = ?",
            new String[]{String.valueOf(categoryId)}
        );
    }
    
    // ================== POMOĆNE METODE ==================
    
    /**
     * Konvertuje Cursor red u Task objekat
     * @param cursor kursor sa podacima
     * @return Task objekat
     */
    private Task cursorToTask(Cursor cursor) {
        Task task = new Task();
        
        task.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_ID)));
        task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_TITLE)));
        task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_DESCRIPTION)));
        task.setPriority(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_PRIORITY)));
        task.setCategoryId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_CATEGORY_ID)));
        task.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_STATUS)));
        task.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_IS_COMPLETED)) == 1);
        task.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_CREATED_AT)));
        task.setCompletedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_COMPLETED_AT)));
        task.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TASK_PHONE)));
        
        return task;
    }
    
    /**
     * Konvertuje Cursor red u Category objekat
     * @param cursor kursor sa podacima
     * @return Category objekat
     */
    private Category cursorToCategory(Cursor cursor) {
        Category category = new Category();
        
        category.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ID)));
        category.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_NAME)));
        category.setColor(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_COLOR)));
        category.setIconName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ICON)));
        category.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_IS_ACTIVE)) == 1);
        
        return category;
    }
    
    /**
     * Pretraga zadataka po nazivu
     * @param query tekst za pretragu
     * @return lista pronađenih zadataka
     */
    public List<Task> searchTasks(String query) {
        Log.d(TAG, "searchTasks: Pretraga za '" + query + "'");
        
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseHelper.TABLE_TASKS,
            null,
            DatabaseHelper.COLUMN_TASK_TITLE + " LIKE ? OR " +
            DatabaseHelper.COLUMN_TASK_DESCRIPTION + " LIKE ?",
            new String[]{"%" + query + "%", "%" + query + "%"},
            null, null,
            DatabaseHelper.COLUMN_TASK_CREATED_AT + " DESC"
        );
        
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor));
        }
        cursor.close();
        
        return tasks;
    }
}
