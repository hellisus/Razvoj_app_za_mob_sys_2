package com.example.razvoj_app_za_mob_sys.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.razvoj_app_za_mob_sys.fragments.AddTaskFragment;
import com.example.razvoj_app_za_mob_sys.fragments.ExtrasFragment;
import com.example.razvoj_app_za_mob_sys.fragments.HomeFragment;
import com.example.razvoj_app_za_mob_sys.fragments.SettingsFragment;
import com.example.razvoj_app_za_mob_sys.fragments.TasksFragment;

/**
 * Adapter za ViewPager2 koji upravlja fragmentima
 * Svaki tab ima svoj fragment
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class ViewPagerAdapter extends FragmentStateAdapter {
    
    // Broj tabova/fragmenata
    private static final int NUM_PAGES = 5;
    
    // Naslovi tabova
    private static final String[] TAB_TITLES = {
        "Početna",
        "Zadaci",
        "Dodaj",
        "Podešavanja",
        "Dodatno"
    };
    
    /**
     * Konstruktor
     * @param fragmentActivity aktivnost koja sadrži ViewPager
     */
    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }
    
    /**
     * Kreira fragment za datu poziciju
     * @param position pozicija taba
     * @return odgovarajući fragment
     */
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new HomeFragment();
            case 1:
                return new TasksFragment();
            case 2:
                return new AddTaskFragment();
            case 3:
                return new SettingsFragment();
            case 4:
                return new ExtrasFragment();
            default:
                return new HomeFragment();
        }
    }
    
    /**
     * Vraća ukupan broj stranica/tabova
     * @return broj stranica
     */
    @Override
    public int getItemCount() {
        return NUM_PAGES;
    }
    
    /**
     * Vraća naslov taba za datu poziciju
     * @param position pozicija taba
     * @return naslov taba
     */
    public static String getTabTitle(int position) {
        if (position >= 0 && position < TAB_TITLES.length) {
            return TAB_TITLES[position];
        }
        return "";
    }
    
    /**
     * Vraća ID ikone za datu poziciju taba
     * @param position pozicija taba
     * @return resource ID ikone
     */
    public static int getTabIcon(int position) {
        switch (position) {
            case 0:
                return com.example.razvoj_app_za_mob_sys.R.drawable.ic_home;
            case 1:
                return com.example.razvoj_app_za_mob_sys.R.drawable.ic_tasks;
            case 2:
                return com.example.razvoj_app_za_mob_sys.R.drawable.ic_add;
            case 3:
                return com.example.razvoj_app_za_mob_sys.R.drawable.ic_settings;
            case 4:
                return com.example.razvoj_app_za_mob_sys.R.drawable.ic_extras;
            default:
                return com.example.razvoj_app_za_mob_sys.R.drawable.ic_home;
        }
    }
}
