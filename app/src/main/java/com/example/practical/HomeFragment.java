package com.example.practical;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    RecyclerView rvMovies;
    MovieAdapter adapter;
    List<Movie> movieList;
    DatabaseHelper db;

    // تعريف زراير التصنيفات
    Button btnAll, btnAction, btnDrama, btnComedy;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 1. التعريفات
        rvMovies = view.findViewById(R.id.rvMovies);
        btnAll = view.findViewById(R.id.btnCatAll);
        btnAction = view.findViewById(R.id.btnCatAction);
        btnDrama = view.findViewById(R.id.btnCatDrama);
        btnComedy = view.findViewById(R.id.btnCatComedy);
        Button btnAdd = view.findViewById(R.id.btnGoToAdd);

        rvMovies.setLayoutManager(new LinearLayoutManager(getContext()));
        db = new DatabaseHelper(getContext());
        movieList = new ArrayList<>();

        // 2. إعداد المحول
        adapter = new MovieAdapter(getContext(), movieList, new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                Intent intent = new Intent(getContext(), DetailsActivity.class);
                intent.putExtra("id", movie.getId());
                intent.putExtra("title", movie.getTitle());
                intent.putExtra("desc", movie.getDescription());
                intent.putExtra("category", movie.getCategory());
                intent.putExtra("rating", movie.getRating());
                intent.putExtra("imageUri", movie.getImageUri());
                startActivity(intent);
            }
        });
        rvMovies.setAdapter(adapter);

        // 3. برمجة زراير الفلتر
        btnAll.setOnClickListener(v -> filterMovies("All"));
        btnAction.setOnClickListener(v -> filterMovies("Action"));
        btnDrama.setOnClickListener(v -> filterMovies("Drama"));
        btnComedy.setOnClickListener(v -> filterMovies("Comedy"));

        // 4. برمجة زرار الإضافة
        btnAdd.setOnClickListener(v -> startActivity(new Intent(getContext(), AddMovieActivity.class)));

        // تحميل كل الأفلام في البداية
        filterMovies("All");

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // لما نرجع للصفحة نعرض الكل افتراضياً أو ممكن تحفظ آخر اختيار
        filterMovies("All");
    }

    // --- دالة الفلترة السحرية ---
    private void filterMovies(String category) {
        // 1. نجيب كل الأفلام من الداتابيز الأول
        ArrayList<Movie> allMovies = db.getAllMovies();

        // 2. نفضي القائمة المعروضة حالياً
        movieList.clear();

        // 3. نختار الأفلام حسب التصنيف
        if (category.equals("All")) {
            // لو اخترنا الكل، نضيف كله
            movieList.addAll(allMovies);
            updateButtonsColor(btnAll); // نغير لون الزرار النشط
        } else {
            // لو اخترنا تصنيف معين، نلف على الأفلام ونشوف مين تبعنا
            for (Movie movie : allMovies) {
                // بنستخدم equalsIgnoreCase عشان لو مكتوبة action أو Action الاتنين يمشوا
                if (movie.getCategory().equalsIgnoreCase(category)) {
                    movieList.add(movie);
                }
            }
            // نغير لون الزرار حسب اللي اخترناه
            if(category.equals("Action")) updateButtonsColor(btnAction);
            if(category.equals("Drama")) updateButtonsColor(btnDrama);
            if(category.equals("Comedy")) updateButtonsColor(btnComedy);
        }

        // 4. نبلغ الـ Adapter إن البيانات اتغيرت عشان يحدث الشاشة
        adapter.notifyDataSetChanged();
    }

    // دالة تجميلية: بتخلي الزرار اللي شغال لونه مميز والباقي رمادي
    private void updateButtonsColor(Button activeBtn) {
        // نرجع كله رمادي الأول
        btnAll.setBackgroundColor(Color.LTGRAY);
        btnAction.setBackgroundColor(Color.LTGRAY);
        btnDrama.setBackgroundColor(Color.LTGRAY);
        btnComedy.setBackgroundColor(Color.LTGRAY);

        // نخلي اللي اخترناه لونه مميز (بنفسجي مثلاً)
        activeBtn.setBackgroundColor(Color.parseColor("#6200EE"));
        activeBtn.setTextColor(Color.WHITE);
    }
}