package com.example.practical;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MovieProvider extends ContentProvider {

    // 1. تعريف الرابط (Authority & URI)
    // لازم الاسم ده يكون مميز، عادة بنحط اسم الباكدج + كلمة provider
    public static final String AUTHORITY = "com.example.practical.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/movies");

    // أكواد لتمييز الطلبات
    static final int MOVIES = 1;
    static final int MOVIE_ID = 2;

    static final UriMatcher uriMatcher;
    static {
        uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        uriMatcher.addURI(AUTHORITY, "movies", MOVIES);       // لجلب كل الأفلام
        uriMatcher.addURI(AUTHORITY, "movies/#", MOVIE_ID);   // لجلب فيلم محدد بالـ ID
    }

    DatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        // تجهيز الداتابيز
        dbHelper = new DatabaseHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        switch (uriMatcher.match(uri)) {
            case MOVIES:
                // هات كل الجدول
                cursor = db.query("movies", projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case MOVIE_ID:
                // هات سطر واحد بس بالـ ID
                selection = "id=?";
                selectionArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};
                cursor = db.query("movies", projection, selection, selectionArgs, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }

        // إعلام أي حد بيراقب الداتابيز إن حصل تغيير (لو احتجنا)
        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    // الدوال دي مش ضرورية أوي للقراءة بس لازم تكون موجودة (Boilerplate)
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return "vnd.android.cursor.dir/vnd.com.example.practical.movies";
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null; // مش مطلوب منك تخلي تطبيقات تانية تضيف عندك
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) {
        return 0;
    }
}