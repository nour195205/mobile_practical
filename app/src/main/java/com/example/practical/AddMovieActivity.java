package com.example.practical;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

public class AddMovieActivity extends AppCompatActivity {

    EditText etTitle, etDesc, etCategory;
    RatingBar rbRating;
    Button btnSave, btnPickImage;
    ImageView imgPreview;
    DatabaseHelper db;
    MediaPlayer mediaPlayer;
    Uri selectedImageUri = null;

    // New way to handle activity result
    ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            // Persist permission so we can read this URI later even after restart
                            try {
                                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (SecurityException e) {
                                e.printStackTrace();
                            }
                            selectedImageUri = uri;
                            imgPreview.setImageURI(uri);
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);

        mediaPlayer = MediaPlayer.create(this, R.raw.store);
        mediaPlayer.setLooping(true);
        mediaPlayer.start();

        etTitle = findViewById(R.id.etTitle);
        etDesc = findViewById(R.id.etDesc);
        etCategory = findViewById(R.id.etCategory);
        rbRating = findViewById(R.id.rbAddRating);
        btnSave = findViewById(R.id.btnSaveMovie);
        btnPickImage = findViewById(R.id.btnPickImage);
        imgPreview = findViewById(R.id.imgPreview);
        
        db = new DatabaseHelper(this);

        btnPickImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                imagePickerLauncher.launch(intent);
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTitle.getText().toString();
                String desc = etDesc.getText().toString();
                String cat = etCategory.getText().toString();
                float rating = rbRating.getRating();
                String imageUriString = (selectedImageUri != null) ? selectedImageUri.toString() : "";

                if (title.isEmpty() || desc.isEmpty()) {
                    Toast.makeText(AddMovieActivity.this, "Complete all fields", Toast.LENGTH_SHORT).show();
                } else {
                    boolean success = db.addMovie(title, desc, cat, rating, imageUriString);
                    if (success) {
                        showNotification();
                        Toast.makeText(AddMovieActivity.this, "Saved!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AddMovieActivity.this, "Error saving movie", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void showNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "movie_channel_id";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Movie Updates", NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Movie App")
                .setContentText("New movie added successfully!")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        manager.notify(1, builder.build());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
    }
}