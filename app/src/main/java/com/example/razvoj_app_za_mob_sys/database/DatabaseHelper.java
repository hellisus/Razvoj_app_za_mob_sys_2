package com.example.razvoj_app_za_mob_sys.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

/**
 * Helper klasa za rad sa SQLite bazom podataka
 * Kreira i upravlja bazom podataka aplikacije
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    
    // Tag za logovanje
    private static final String TAG = "DatabaseHelper";
    
    // Informacije o bazi podataka
    private static final String DATABASE_NAME = "licni_organizator.db";
    private static final int DATABASE_VERSION = 1;
    
    // ============== TABELA ZADATAKA ==============
    public static final String TABLE_TASKS = "tasks";
    public static final String COLUMN_TASK_ID = "_id";
    public static final String COLUMN_TASK_TITLE = "title";
    public static final String COLUMN_TASK_DESCRIPTION = "description";
    public static final String COLUMN_TASK_PRIORITY = "priority";
    public static final String COLUMN_TASK_CATEGORY_ID = "category_id";
    public static final String COLUMN_TASK_STATUS = "status";
    public static final String COLUMN_TASK_IS_COMPLETED = "is_completed";
    public static final String COLUMN_TASK_CREATED_AT = "created_at";
    public static final String COLUMN_TASK_COMPLETED_AT = "completed_at";
    public static final String COLUMN_TASK_PHONE = "phone_number";
    
    // ============== TABELA KATEGORIJA ==============
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COLUMN_CATEGORY_ID = "_id";
    public static final String COLUMN_CATEGORY_NAME = "name";
    public static final String COLUMN_CATEGORY_COLOR = "color";
    public static final String COLUMN_CATEGORY_ICON = "icon_name";
    public static final String COLUMN_CATEGORY_IS_ACTIVE = "is_active";
    
    // SQL upit za kreiranje tabele zadataka
    private static final String CREATE_TABLE_TASKS = 
        "CREATE TABLE " + TABLE_TASKS + " (" +
        COLUMN_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_TASK_TITLE + " TEXT NOT NULL, " +
        COLUMN_TASK_DESCRIPTION + " TEXT, " +
        COLUMN_TASK_PRIORITY + " INTEGER DEFAULT 0, " +
        COLUMN_TASK_CATEGORY_ID + " INTEGER DEFAULT 0, " +
        COLUMN_TASK_STATUS + " INTEGER DEFAULT 0, " +
        COLUMN_TASK_IS_COMPLETED + " INTEGER DEFAULT 0, " +
        COLUMN_TASK_CREATED_AT + " INTEGER, " +
        COLUMN_TASK_COMPLETED_AT + " INTEGER, " +
        COLUMN_TASK_PHONE + " TEXT, " +
        "FOREIGN KEY(" + COLUMN_TASK_CATEGORY_ID + ") REFERENCES " + 
        TABLE_CATEGORIES + "(" + COLUMN_CATEGORY_ID + ")" +
        ");";
    
    // SQL upit za kreiranje tabele kategorija
    private static final String CREATE_TABLE_CATEGORIES = 
        "CREATE TABLE " + TABLE_CATEGORIES + " (" +
        COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_CATEGORY_NAME + " TEXT NOT NULL, " +
        COLUMN_CATEGORY_COLOR + " TEXT, " +
        COLUMN_CATEGORY_ICON + " TEXT, " +
        COLUMN_CATEGORY_IS_ACTIVE + " INTEGER DEFAULT 1" +
        ");";
    
    // Singleton instanca
    private static DatabaseHelper instance;
    
    /**
     * Privatni konstruktor - koristi getInstance() metodu
     * @param context kontekst aplikacije
     */
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    /**
     * Singleton pattern - vraća jedinstvenu instancu DatabaseHelper-a
     * @param context kontekst aplikacije
     * @return DatabaseHelper instanca
     */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    /**
     * Poziva se kada se baza prvi put kreira
     * @param db SQLite baza podataka
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: Kreiranje baze podataka");
        
        // Kreiraj tabele
        db.execSQL(CREATE_TABLE_CATEGORIES);
        db.execSQL(CREATE_TABLE_TASKS);
        
        // Ubaci podrazumevane kategorije
        insertDefaultCategories(db);
        
        Log.d(TAG, "onCreate: Baza podataka uspešno kreirana");
    }
    
    /**
     * Poziva se kada se verzija baze promeni (upgrade)
     * @param db SQLite baza podataka
     * @param oldVersion stara verzija
     * @param newVersion nova verzija
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "onUpgrade: Nadogradnja baze sa verzije " + oldVersion + " na " + newVersion);
        
        // Obriši stare tabele i kreiraj nove
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        
        onCreate(db);
    }
    
    /**
     * Poziva se kada se verzija baze smanji (downgrade)
     * @param db SQLite baza podataka
     * @param oldVersion stara verzija
     * @param newVersion nova verzija
     */
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
    
    /**
     * Omogućava foreign key constraints
     * @param db SQLite baza podataka
     */
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }
    
    /**
     * Ubacuje podrazumevane kategorije u bazu
     * @param db SQLite baza podataka
     */
    private void insertDefaultCategories(SQLiteDatabase db) {
        Log.d(TAG, "insertDefaultCategories: Ubacivanje podrazumevanih kategorija");
        
        // Kategorija: Posao
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + 
            COLUMN_CATEGORY_NAME + ", " + COLUMN_CATEGORY_COLOR + ", " + 
            COLUMN_CATEGORY_ICON + ") VALUES ('Posao', '#2196F3', 'ic_work')");
        
        // Kategorija: Lično
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + 
            COLUMN_CATEGORY_NAME + ", " + COLUMN_CATEGORY_COLOR + ", " + 
            COLUMN_CATEGORY_ICON + ") VALUES ('Lično', '#9C27B0', 'ic_personal')");
        
        // Kategorija: Kupovina
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + 
            COLUMN_CATEGORY_NAME + ", " + COLUMN_CATEGORY_COLOR + ", " + 
            COLUMN_CATEGORY_ICON + ") VALUES ('Kupovina', '#FF9800', 'ic_shopping')");
        
        // Kategorija: Zdravlje
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + 
            COLUMN_CATEGORY_NAME + ", " + COLUMN_CATEGORY_COLOR + ", " + 
            COLUMN_CATEGORY_ICON + ") VALUES ('Zdravlje', '#4CAF50', 'ic_health')");
    }
    
    /**
     * Briše sve podatke iz baze (za testiranje)
     */
    public void clearAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_TASKS);
        db.execSQL("DELETE FROM " + TABLE_CATEGORIES);
        insertDefaultCategories(db);
        Log.d(TAG, "clearAllData: Svi podaci obrisani");
    }
    
    /**
     * Vraća broj zadataka u bazi
     * @return broj zadataka
     */
    public int getTaskCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + TABLE_TASKS, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    
    /**
     * Vraća broj kategorija u bazi
     * @return broj kategorija
     */
    public int getCategoryCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + TABLE_CATEGORIES, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}
