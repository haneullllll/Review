package com.example.mainactivity.Ranking;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mainactivity.DetailActivity;
import com.example.mainactivity.R;
import com.example.mainactivity.model.TmdbItem;

import java.util.ArrayList;
import java.util.List;

public class RankingAdapter extends RecyclerView.Adapter<RankingItemHolder> {

    private List<TmdbItem> list = new ArrayList<>();
    private Context context;

    public RankingAdapter(Context context) {
        this.context = context;
    }

    public void setList(List<TmdbItem> newList) {
        list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RankingItemHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.ranking_item, parent, false);
        return new RankingItemHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RankingItemHolder h, int position) {
        TmdbItem item = list.get(position);

        // 1) 랭킹 숫자 표시
        h.tvRank.setText(String.valueOf(position + 1));

        // 2) 제목 처리

        String displayTitle = item.title;
        if (displayTitle == null || displayTitle.isEmpty()) {
            displayTitle = item.name;
        }
        h.txvTitle1.setText(displayTitle);

        // 3) 타입 (movie / tv_series)
        String type;
        if (item.title != null && !item.title.isEmpty()) {
            type = "Movie";
        } else {
            type = "TV series";
        }
        h.txtType2.setText(type);

        // 4) 포스터
        String posterUrl = "https://image.tmdb.org/t/p/w500" + item.poster_path;
        Glide.with(context).load(posterUrl).into(h.imgPoster1);

        // 5) 클릭 → 상세페이지 이동

        String finalTitle = displayTitle;

        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, DetailActivity.class);

            i.putExtra("title", finalTitle);
            i.putExtra("poster", item.poster_path);
            i.putExtra("overview", item.overview);
            i.putExtra("vote_average", String.valueOf(item.vote_average));
            i.putExtra("release_date", item.release_date);
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}