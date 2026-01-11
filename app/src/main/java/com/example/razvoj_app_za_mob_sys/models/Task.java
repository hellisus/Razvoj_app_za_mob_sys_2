package com.example.razvoj_app_za_mob_sys.models;

/**
 * Model klasa koja predstavlja zadatak u aplikaciji
 * Sadrži sve informacije o jednom zadatku
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class Task {
    
    // Identifikator zadatka u bazi podataka
    private long id;
    
    // Naziv zadatka
    private String title;
    
    // Opis zadatka
    private String description;
    
    // Prioritet: 0 = nizak, 1 = srednji, 2 = visok
    private int priority;
    
    // ID kategorije kojoj pripada zadatak
    private long categoryId;
    
    // Status: 0 = novi, 1 = u toku, 2 = završen, 3 = otkazan
    private int status;
    
    // Da li je zadatak završen
    private boolean isCompleted;
    
    // Datum kreiranja (timestamp)
    private long createdAt;
    
    // Datum završetka (timestamp)
    private long completedAt;
    
    // Broj telefona za SMS podsetnik
    private String phoneNumber;
    
    /**
     * Prazan konstruktor - potreban za kreiranje novih zadataka
     */
    public Task() {
        this.createdAt = System.currentTimeMillis();
        this.status = 0;
        this.isCompleted = false;
    }
    
    /**
     * Konstruktor sa osnovnim parametrima
     * @param title naziv zadatka
     * @param description opis zadatka
     * @param priority prioritet (0-2)
     */
    public Task(String title, String description, int priority) {
        this();
        this.title = title;
        this.description = description;
        this.priority = priority;
    }
    
    /**
     * Potpuni konstruktor - koristi se pri učitavanju iz baze
     * @param id identifikator
     * @param title naziv
     * @param description opis
     * @param priority prioritet
     * @param categoryId ID kategorije
     * @param status status zadatka
     * @param isCompleted da li je završen
     * @param createdAt datum kreiranja
     */
    public Task(long id, String title, String description, int priority, 
                long categoryId, int status, boolean isCompleted, long createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.categoryId = categoryId;
        this.status = status;
        this.isCompleted = isCompleted;
        this.createdAt = createdAt;
    }
    
    // ============== GETTERI I SETTERI ==============
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public long getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }
    
    public int getStatus() {
        return status;
    }
    
    public void setStatus(int status) {
        this.status = status;
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        isCompleted = completed;
        if (completed) {
            this.completedAt = System.currentTimeMillis();
            this.status = 2; // Status završen
        }
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(long completedAt) {
        this.completedAt = completedAt;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    // ============== POMOĆNE METODE ==============
    
    /**
     * Vraća naziv prioriteta na srpskom jeziku
     * @return naziv prioriteta
     */
    public String getPriorityName() {
        switch (priority) {
            case 0: return "Nizak";
            case 1: return "Srednji";
            case 2: return "Visok";
            default: return "Nepoznat";
        }
    }
    
    /**
     * Vraća naziv statusa na srpskom jeziku
     * @return naziv statusa
     */
    public String getStatusName() {
        switch (status) {
            case 0: return "Novi";
            case 1: return "U toku";
            case 2: return "Završen";
            case 3: return "Otkazan";
            default: return "Nepoznat";
        }
    }
    
    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", priority=" + getPriorityName() +
                ", status=" + getStatusName() +
                ", isCompleted=" + isCompleted +
                '}';
    }
}
