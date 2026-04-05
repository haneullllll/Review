package com.example.mainactivity.searchActivity;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mainactivity.DetailActivity;
import com.example.mainactivity.R;
import com.example.mainactivity.model.TmdbItem;

import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<TmdbItem> list;
    private Context context;

    public SearchAdapter(List<TmdbItem> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.search_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int pos) {
        TmdbItem item = list.get(pos);

        // 제목
        String title = item.title != null ? item.title : item.name;

        // 부제목
        String subtitle = item.original_title != null
                ? item.original_title
                : item.original_name;

        // 출시일
        String releaseDate = item.release_date != null
                ? item.release_date
                : item.first_air_date;

        // RecyclerView UI 설정
        h.txtTitle.setText(title);
        h.txtType.setText(item.media_type);

        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + item.poster_path)
                .placeholder(R.drawable.ic_menu_gallery)
                .into(h.imgPoster);

        // 클릭 이벤트
        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, DetailActivity.class);

            i.putExtra("poster", item.poster_path);
            i.putExtra("title", title);
            i.putExtra("subtitle", subtitle);
            i.putExtra("vote_average", String.valueOf(item.vote_average));
            i.putExtra("release_date", releaseDate);
            i.putExtra("overview", item.overview);

            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imgPoster;
        TextView txtTitle, txtType;

        public ViewHolder(View v) {
            super(v);
            imgPoster = v.findViewById(R.id.imgPoster);
            txtTitle = v.findViewById(R.id.txtTitle);
            txtType = v.findViewById(R.id.txtType);
        }
    }
}
