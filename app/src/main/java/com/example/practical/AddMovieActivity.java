package com.example.practical;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

public class AddMovieActivity extends AppCompatActivity {

    EditText etTitle, etDesc, etCategory;
    RatingBar rbRating;
    Button btnSave;
    DatabaseHelper db;
    MediaPlayer mediaPlayer; // مشغل الصوت الخاص بالصفحة دي

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);

        // 1. تشغيل الصوت فور فتح الصفحة
        mediaPlayer = MediaPlayer.create(this, R.raw.store); // تأكد ان اسم الملف store
        mediaPlayer.setLooping(true); // يفضل يزن لحد ما نخرج
        mediaPlayer.start();

        // 2. التعريفات
        etTitle = findViewById(R.id.etTitle);
        etDesc = findViewById(R.id.etDesc);
        etCategory = findViewById(R.id.etCategory);
        rbRating = findViewById(R.id.rbAddRating);
        btnSave = findViewById(R.id.btnSaveMovie);
        db = new DatabaseHelper(this);

        // 3. زر الحفظ
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTitle.getText().toString();
                String desc = etDesc.getText().toString();
                String cat = etCategory.getText().toString();
                float rating = rbRating.getRating();

                if (title.isEmpty() || desc.isEmpty()) {
                    Toast.makeText(AddMovieActivity.this, "أكمل البيانات", Toast.LENGTH_SHORT).show();
                } else {
                    boolean success = db.addMovie(title, desc, cat, rating);
                    if (success) {
                        showNotification(); // إظهار الإشعار
                        Toast.makeText(AddMovieActivity.this, "تم الحفظ!", Toast.LENGTH_SHORT).show();
                        finish(); // قفل الصفحة والرجوع
                    } else {
                        Toast.makeText(AddMovieActivity.this, "حدث خطأ", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    // دالة لعمل الإشعار
    private void showNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "movie_channel_id";

        // إنشاء القناة (مطلوب لأندرويد 8 وما فوق)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Movie Updates", NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info) // أيقونة للإشعار
                .setContentTitle("تطبيق الأفلام")
                .setContentText("تمت إضافة فيلم جديد بنجاح!")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        manager.notify(1, builder.build());
    }

    // لما نخرج من الصفحة، نوقف الصوت
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
    }
}