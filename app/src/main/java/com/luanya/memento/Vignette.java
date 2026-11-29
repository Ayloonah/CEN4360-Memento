package com.luanya.memento;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

@Entity(tableName = "vignettes")
public class Vignette {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private String date;
    private String location;
    private String weather;
    private int temp;
    private String journalEntry;
    private boolean isFavorite;
    private int mood;
    private String imagePath;

    // Constructor
    public Vignette (int id, String title, String date, String location,
                    String weather, int temp, String journalEntry,
                    boolean isFavorite, int mood, String imagePath) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.location = location;
        this.weather = weather;
        this.temp = temp;
        this.journalEntry = journalEntry;
        this.isFavorite = isFavorite;
        this.mood = mood;
        this.imagePath = imagePath;
    }

    // Getter methods
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public String getFormattedDate() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMMM d, yyyy");
        LocalDateTime ldt = LocalDateTime.parse(date, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        return ldt.format(dtf);
    }

    public String getLocation() {
        return location;
    }

    public String getWeather() {
        return weather;
    }

    public int getTemp() {
        return temp;
    }

    public String getJournalEntry() {
        return journalEntry;
    }

    public boolean getIsFavorite() {
        return isFavorite;
    }

    public int getMood() {
        return mood;
    }

    public String getImagePath() {
        return imagePath;
    }

    // Setter methods
    public void setIsFavorite(boolean fave) {
        isFavorite = fave;
    }
}
