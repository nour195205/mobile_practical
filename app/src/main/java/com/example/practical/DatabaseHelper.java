package com.example.practical;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MovieApp.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. إنشاء جدول المستخدمين
        db.execSQL("CREATE TABLE users (email TEXT PRIMARY KEY, password TEXT)");

        // 2. إنشاء جدول الأفلام
        // (id, title, description, category, rating, is_fav)
        // is_fav: رقم 0 يعني مش مفضل، 1 يعني مفضل
        db.execSQL("CREATE TABLE movies (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, description TEXT, category TEXT, rating FLOAT, is_fav INTEGER)");

        // 3. إضافة مستخدم افتراضي للتجربة فوراً
        db.execSQL("INSERT INTO users (email, password) VALUES ('admin@test.com', '123456')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS movies");
        onCreate(db);
    }

    // ================== دوال المستخدمين ==================

    // دالة للتحقق من تسجيل الدخول
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email=? AND password=?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ================== دوال الأفلام ==================

    // 1. دالة لإضافة فيلم جديد
    public boolean addMovie(String title, String desc, String cat, float rating) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("description", desc);
        values.put("category", cat);
        values.put("rating", rating);
        values.put("is_fav", 0); // افتراضياً الفيلم مش مفضل

        long result = db.insert("movies", null, values);
        return result != -1;
    }

    // 2. دالة لاسترجاع كل الأفلام (لصفحة HomeFragment)
    public ArrayList<Movie> getAllMovies() {
        ArrayList<Movie> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // هات كل الأفلام
        Cursor cursor = db.rawQuery("SELECT * FROM movies", null);

        if (cursor.moveToFirst()) {
            do {
                // ترتيب الأعمدة: 0=id, 1=title, 2=desc, 3=cat, 4=rating
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String desc = cursor.getString(2);
                String cat = cursor.getString(3);
                float rating = cursor.getFloat(4);

                list.add(new Movie(id, title, desc, cat, rating));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // 3. دالة لإضافة الفيلم للمفضلة (تحديث خانة is_fav لتصبح 1)
    public void addToFavorites(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_fav", 1);

        // عدل الفيلم اللي الـ id بتاعه بيساوي الـ id اللي جاي
        db.update("movies", values, "id=?", new String[]{String.valueOf(id)});
    }

    // 4. دالة لاسترجاع الأفلام المفضلة فقط (لصفحة FavFragment)
    public ArrayList<Movie> getFavMovies() {
        ArrayList<Movie> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // هات الأفلام اللي is_fav بتاعها بـ 1
        Cursor cursor = db.rawQuery("SELECT * FROM movies WHERE is_fav=1", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String title = cursor.getString(1);
                String desc = cursor.getString(2);
                String cat = cursor.getString(3);
                float rating = cursor.getFloat(4);

                list.add(new Movie(id, title, desc, cat, rating));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // 1. دالة لحذف الفيلم من المفضلة (ترجيع is_fav لـ 0)
    public void removeFromFavorites(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_fav", 0); // 0 يعني مش مفضل
        db.update("movies", values, "id=?", new String[]{String.valueOf(id)});
    }

    // 2. دالة عشان نعرف هل الفيلم ده حالياً مفضل ولا لأ؟
    public boolean isFavorite(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        // دور على الفيلم ده بشرط إنه يكون is_fav = 1
        Cursor cursor = db.rawQuery("SELECT * FROM movies WHERE id=? AND is_fav=1", new String[]{String.valueOf(id)});
        boolean exists = cursor.getCount() > 0; // لو لقينا نتيجة يبقى هو مفضل
        cursor.close();
        return exists;
    }
    // دالة لحذف فيلم نهائياً من الداتابيز
    public void deleteMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // امسح من جدول movies لما الـ id يساوي الرقم اللي باعتينه
        db.delete("movies", "id=?", new String[]{String.valueOf(id)});
    }
}