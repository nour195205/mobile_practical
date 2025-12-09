package com.example.practical;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent; // مهم عشان المشاركة
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DetailsActivity extends AppCompatActivity {

    // تعريف العناصر
    TextView tvTitle, tvDesc, tvCategory;
    RatingBar rbRating, rbUserRating;
    Button btnAddFav, btnSubmitRating, btnShareMovie; 
    android.widget.ImageView btnDeleteMovie;
    android.widget.ImageView imgPoster; // New Image View
    DatabaseHelper db;

    int movieId = 0;
    boolean isMovieFav = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        // 1. ربط العناصر
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvDesc = findViewById(R.id.tvDetailDesc);
        tvCategory = findViewById(R.id.tvDetailCategory);
        rbRating = findViewById(R.id.rbDetailRating);
        rbUserRating = findViewById(R.id.rbUserRating);
        imgPoster = findViewById(R.id.imgDetailPoster); // bind image

        btnAddFav = findViewById(R.id.btnAddFav);
        btnSubmitRating = findViewById(R.id.btnSubmitRating);
        btnDeleteMovie = findViewById(R.id.btnDeleteMovie);
        btnShareMovie = findViewById(R.id.btnShareMovie);

        db = new DatabaseHelper(this);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            movieId = extras.getInt("id");
            tvTitle.setText(extras.getString("title"));
            tvDesc.setText(extras.getString("desc"));
            tvCategory.setText(extras.getString("category"));
            rbRating.setRating(extras.getFloat("rating"));
            
            String uriString = extras.getString("imageUri");
            if (uriString != null && !uriString.isEmpty()) {
                imgPoster.setImageURI(android.net.Uri.parse(uriString));
            }
        }

        if (movieId != 0) {
            isMovieFav = db.isFavorite(movieId);
            updateButtonShape();
        }

        // --- برمجة زرار المشاركة (الجديد) ---
        btnShareMovie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1. تجهيز النص اللي هيتبعت
                String shareBody = "شوف الفيلم الجامد ده: " + tvTitle.getText().toString() + "\n\n"
                        + "القصة: " + tvDesc.getText().toString() + "\n\n"
                        + "تم الإرسال من تطبيقي الخاص 😎";

                // 2. تجهيز أمر المشاركة
                Intent sharingIntent = new Intent(Intent.ACTION_SEND);
                sharingIntent.setType("text/plain"); // نوع البيانات نص
                sharingIntent.putExtra(Intent.EXTRA_SUBJECT, "ترشيح فيلم");
                sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);

                // 3. فتح القائمة (واتساب، ماسنجر، تليجرام...)
                startActivity(Intent.createChooser(sharingIntent, "شارك الفيلم عبر"));
            }
        });
        // ------------------------------------

        // برمجة زرار المفضلة
        btnAddFav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isMovieFav) {
                    db.removeFromFavorites(movieId);
                    isMovieFav = false;
                    Toast.makeText(DetailsActivity.this, "تم الحذف من المفضلة 💔", Toast.LENGTH_SHORT).show();
                } else {
                    db.addToFavorites(movieId);
                    isMovieFav = true;
                    Toast.makeText(DetailsActivity.this, "تمت الإضافة للمفضلة ❤️", Toast.LENGTH_SHORT).show();
                }
                updateButtonShape();
            }
        });

        // برمجة زرار الحذف (مع التأكيد)
        btnDeleteMovie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(DetailsActivity.this)
                        .setTitle("تأكيد الحذف")
                        .setMessage("هل أنت متأكد أنك تريد حذف هذا الفيلم نهائياً؟")
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .setPositiveButton("نعم، احذف", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                db.deleteMovie(movieId);
                                Toast.makeText(DetailsActivity.this, "تم حذف الفيلم 🗑️", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
            }
        });

        // زرار التقييم
        btnSubmitRating.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                float userRating = rbUserRating.getRating();
                Toast.makeText(DetailsActivity.this, "شكراً لتقييمك: " + userRating, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateButtonShape() {
        if (isMovieFav) {
            btnAddFav.setText("إزالة من المفضلة 💔");
            btnAddFav.setBackgroundColor(Color.GRAY);
        } else {
            btnAddFav.setText("إضافة للمفضلة ❤️");
            btnAddFav.setBackgroundColor(Color.parseColor("#E91E63"));
        }
    }
}