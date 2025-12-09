package com.example.practical;

public class Movie {
    int id;
    String title;
    String description;
    String category;
    float rating;
    String imageUri;

    // ده Constructor عشان نسهل إنشاء الفيلم
    public Movie(int id, String title, String description, String category, float rating, String imageUri) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.rating = rating;
        this.imageUri = imageUri;
    }

    // دوال عشان نجيب البيانات (Getters)
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public float getRating() { return rating; }
    public int getId() { return id; }
    public String getImageUri() { return imageUri; }
}