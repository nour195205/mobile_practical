package com.example.practical;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. ربط العناصر بالـ XML
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // تجهيز الداتابيز
        db = new DatabaseHelper(this);

        // 2. برمجة الزرار
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString();
                String pass = etPassword.getText().toString();

                if(email.equals("") || pass.equals("")) {
                    Toast.makeText(LoginActivity.this, "من فضلك ادخل البيانات", Toast.LENGTH_SHORT).show();
                } else {
                    // التحقق من الداتابيز
                    boolean check = db.checkUser(email, pass);
                    if(check) {
                        // أ) تشغيل خدمة الصوت
                        Intent musicIntent = new Intent(LoginActivity.this, MusicService.class);
                        startService(musicIntent);

                        // ب) الانتقال للصفحة الرئيسية
                        Toast.makeText(LoginActivity.this, "تم الدخول بنجاح", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish(); // عشان ميرجعش لصفحة الدخول تاني لو ضغط Back
                    } else {
                        Toast.makeText(LoginActivity.this, "الايميل أو الباسورد غلط", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}