package com.example.razvoj_app_za_mob_sys.models;

/**
 * Model klasa koja predstavlja kategoriju zadatka
 * Koristi se za grupisanje zadataka po tipu
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class Category {
    
    // Identifikator kategorije u bazi podataka
    private long id;
    
    // Naziv kategorije
    private String name;
    
    // Boja kategorije (hex format, npr. "#FF5722")
    private String color;
    
    // Ikona kategorije (naziv resursa)
    private String iconName;
    
    // Da li je kategorija aktivna
    private boolean isActive;
    
    /**
     * Prazan konstruktor
     */
    public Category() {
        this.isActive = true;
    }
    
    /**
     * Konstruktor sa osnovnim parametrima
     * @param name naziv kategorije
     * @param color boja u hex formatu
     */
    public Category(String name, String color) {
        this();
        this.name = name;
        this.color = color;
    }
    
    /**
     * Potpuni konstruktor - koristi se pri učitavanju iz baze
     * @param id identifikator
     * @param name naziv
     * @param color boja
     * @param iconName naziv ikone
     * @param isActive da li je aktivna
     */
    public Category(long id, String name, String color, String iconName, boolean isActive) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.iconName = iconName;
        this.isActive = isActive;
    }
    
    // ============== GETTERI I SETTERI ==============
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public String getIconName() {
        return iconName;
    }
    
    public void setIconName(String iconName) {
        this.iconName = iconName;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    @Override
    public String toString() {
        return name; // Koristi se za prikaz u Spinner-u
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Category category = (Category) obj;
        return id == category.id;
    }
    
    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
