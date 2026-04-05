package com.example.mainactivity;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.Html;
import android.graphics.Color;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mainactivity.DetailActivity;
import com.example.mainactivity.R;
import com.example.mainactivity.model.AppDatabase;
import com.example.mainactivity.model.ReviewEntity;

import java.util.ArrayList;
import java.util.List;

public class ReviewListAdapter extends RecyclerView.Adapter<ReviewListAdapter.ViewHolder> {

    private Context context;
    private List<ReviewEntity> reviewList = new ArrayList<>();

    public ReviewListAdapter(Context context) {
        this.context = context;
    }

    // LiveData 업데이트 → RecyclerView 즉시 반영
    public void setReviews(List<ReviewEntity> reviews) {
        this.reviewList = reviews;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_review_poster, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReviewEntity item = reviewList.get(position);

        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + item.poster)
                .into(holder.imgPoster);

        holder.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, DetailActivity.class);




            i.putExtra("title", item.title);
            i.putExtra("poster", item.poster);
            i.putExtra("overview", item.overview);
            i.putExtra("release_date", item.releaseDate);   // 수정됨
            i.putExtra("vote_average", String.valueOf(item.voteAverage)); // 문자열로 변환

            context.startActivity(i);
        });


        holder.itemView.setOnLongClickListener(v -> {

            // 기본 빌더 생성
            AlertDialog.Builder builder = new AlertDialog.Builder(context);

            // 제목과 내용 색상 설정

            String titleHtml = "<font color='#FFFFFF'><b>리뷰 삭제 ! </b></font>";
            String msgHtml = "<font color='#FFFFFF'>이 작품의 리뷰를 삭제하시겠습니까?<br>삭제된 내용은 복구할 수 없습니다.</font>";

            builder.setTitle(Html.fromHtml(titleHtml, Html.FROM_HTML_MODE_LEGACY));
            builder.setMessage(Html.fromHtml(msgHtml, Html.FROM_HTML_MODE_LEGACY));

            //  버튼 설정
            builder.setPositiveButton("삭제", (dialog, which) -> {
                new Thread(() -> {
                    AppDatabase.getInstance(context).reviewDao().deleteById(item.id);
                    ((Activity) context).runOnUiThread(() -> {
                        // 커스텀 레이아웃 가져오기
                        View toastLayout = LayoutInflater.from(context).inflate(R.layout.custom_toast, null);

                        // 멘트 설정
                        android.widget.TextView text = toastLayout.findViewById(R.id.tvToastMsg);
                        text.setText("리뷰가 삭제되었어요 🗑");

                        // 토스트 띄우기
                        Toast toast = new Toast(context);
                        toast.setDuration(Toast.LENGTH_SHORT);
                        toast.setView(toastLayout);
                        toast.show();
                    });
                }).start();
            });

            builder.setNegativeButton("취소", null);

            // 다이얼로그 생성
            AlertDialog dialog = builder.create();


            dialog.setOnShowListener(d -> {


                GradientDrawable background = new GradientDrawable();
                background.setColor(Color.parseColor("#121212")); // 배경색
                background.setCornerRadius(50); // 모서리 둥글게 (숫자 조절 가능)

                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(background);

                }


                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.parseColor("#FFFFFF"));
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.parseColor("#FFFFFF"));


                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTypeface(null, android.graphics.Typeface.BOLD);
            });

            dialog.show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return reviewList != null ? reviewList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPoster;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPoster = itemView.findViewById(R.id.imgPoster);
        }
    }
}
