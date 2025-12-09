package com.example.practical;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class FavFragment extends Fragment {

    RecyclerView rvFav;
    MovieAdapter adapter;
    List<Movie> favList;
    DatabaseHelper db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fav, container, false); // تأكد من اسم ملف xml

        rvFav = view.findViewById(R.id.rvFavMovies);
        rvFav.setLayoutManager(new LinearLayoutManager(getContext()));

        db = new DatabaseHelper(getContext());
        favList = new ArrayList<>();

        // Adapter هنا مش محتاجين نعمل كليك ليسنر (أو ممكن تعمله لو عايز تفتح التفاصيل برضه)
        adapter = new MovieAdapter(getContext(), favList, new MovieAdapter.OnMovieClickListener() {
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

        rvFav.setAdapter(adapter);

        loadFavMovies();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavMovies();
    }

    private void loadFavMovies() {
        if (db != null) {
            favList.clear();
            favList.addAll(db.getFavMovies()); // هنا بننادي دالة المفضلة بس
            adapter.notifyDataSetChanged();
        }
    }
}