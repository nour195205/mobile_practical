package com.example.practical;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MovieApp.db";
    private static final int DATABASE_VERSION = 2; // Incremented version

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (email TEXT PRIMARY KEY, password TEXT)");
        // Added image_uri column
        db.execSQL("CREATE TABLE movies (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, description TEXT, category TEXT, rating FLOAT, is_fav INTEGER, image_uri TEXT)");
        db.execSQL("INSERT INTO users (email, password) VALUES ('admin@test.com', '123456')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Simple migration: Drop and recreate. Warning user about data loss was in plan.
            db.execSQL("DROP TABLE IF EXISTS movies");
            // We keep users table or recreate it too? Let's recreate all for consistency in this simple app.
            db.execSQL("DROP TABLE IF EXISTS users");
            onCreate(db);
        }
    }

    // ================== دوال المستخدمين ==================

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email=? AND password=?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ================== دوال الأفلام ==================

    public boolean addMovie(String title, String desc, String cat, float rating, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", desc);
        values.put("category", cat);
        values.put("rating", rating);
        values.put("is_fav", 0);
        values.put("image_uri", imageUri); // Saving Image URI

        long result = db.insert("movies", null, values);
        return result != -1;
    }

    public ArrayList<Movie> getAllMovies() {
        ArrayList<Movie> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM movies", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String desc = cursor.getString(2);
                String cat = cursor.getString(3);
                float rating = cursor.getFloat(4);
                // Column 5 is is_fav
                // Column 6 is image_uri (if it exists, catch generic index or use name)
                String imageUri = ""; 
                if(cursor.getColumnCount() > 6) {
                     imageUri = cursor.getString(6);
                }

                list.add(new Movie(id, title, desc, cat, rating, imageUri));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void addToFavorites(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_fav", 1);
        db.update("movies", values, "id=?", new String[]{String.valueOf(id)});
    }

    public ArrayList<Movie> getFavMovies() {
        ArrayList<Movie> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM movies WHERE is_fav=1", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String desc = cursor.getString(2);
                String cat = cursor.getString(3);
                float rating = cursor.getFloat(4);
                String imageUri = "";
                if(cursor.getColumnCount() > 6) {
                    imageUri = cursor.getString(6);
                }

                list.add(new Movie(id, title, desc, cat, rating, imageUri));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void removeFromFavorites(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_fav", 0);
        db.update("movies", values, "id=?", new String[]{String.valueOf(id)});
    }

    public boolean isFavorite(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM movies WHERE id=? AND is_fav=1", new String[]{String.valueOf(id)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public void deleteMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("movies", "id=?", new String[]{String.valueOf(id)});
    }
}