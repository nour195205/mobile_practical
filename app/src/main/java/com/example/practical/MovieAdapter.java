package com.example.practical;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    Context context;
    List<Movie> movieList;
    OnMovieClickListener listener;

    // واجهة (Interface) عشان نستقبل الضغط على الفيلم
    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    // الـ Constructor
    public MovieAdapter(Context context, List<Movie> movieList, OnMovieClickListener listener) {
        this.context = context;
        this.movieList = movieList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // هنا بنعرفه يستخدم تصميم item_movie.xml
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        // تعبئة البيانات
        holder.tvTitle.setText(movie.getTitle());
        holder.tvCategory.setText(movie.getCategory());
        holder.rbRating.setRating(movie.getRating());

        // عند الضغط على الكارت
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onMovieClick(movie);
            }
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    // كلاس داخلي لتعريف عناصر التصميم
    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory;
        RatingBar rbRating;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvMovieTitle);
            tvCategory = itemView.findViewById(R.id.tvMovieCategory);
            rbRating = itemView.findViewById(R.id.rbMovieRating);
        }
    }
}