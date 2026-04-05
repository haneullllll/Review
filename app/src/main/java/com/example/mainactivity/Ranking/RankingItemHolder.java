package com.example.mainactivity.Ranking;


import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mainactivity.R;

public class RankingItemHolder extends RecyclerView.ViewHolder {

    TextView tvRank, txvTitle1, txtType2;
    ImageView imgPoster1;

    public RankingItemHolder(@NonNull View itemView) {
        super(itemView);

        tvRank = itemView.findViewById(R.id.tvRank);
        imgPoster1 = itemView.findViewById(R.id.imgPoster1);
        txvTitle1 = itemView.findViewById(R.id.txvTitle1);
        txtType2 = itemView.findViewById(R.id.txtType2);
    }
}

