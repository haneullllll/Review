package com.example.mainactivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.mainactivity.R;
import com.example.mainactivity.ReviewWriteActivity;
import com.example.mainactivity.model.AppDatabase;
import com.example.mainactivity.model.ReviewEntity;

public class DetailActivity extends AppCompatActivity {

    ImageView btnClose, imgPoster;
    TextView tvTitle, tvSubtitle, tvavgscore, release_date, tvsum, tvfeel1;

    //  내 리뷰 UI
    View layoutMyReview, rootView;
    TextView tvMyReviewDate, tvMyReviewText;
    RatingBar ratingMyReview;

    AppCompatButton btnRecord;

    String title;
    String poster;

    private final ActivityResultLauncher<Intent> reviewLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            loadMyReview(title);   //  리뷰 즉시 갱신
                        }
                    }
            );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.detail_activity);



        // XML 연결
        btnClose = findViewById(R.id.btnClose);
        imgPoster = findViewById(R.id.imgPoster);
        tvTitle = findViewById(R.id.tvTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        btnRecord = findViewById(R.id.btnRecord);
        tvavgscore = findViewById(R.id.tvavgscore);
        release_date = findViewById(R.id.release_date);
        tvsum = findViewById(R.id.tvsum);
        tvfeel1 = findViewById(R.id.tvfeel1);

        layoutMyReview = findViewById(R.id.layoutMyReview);
        tvMyReviewDate = findViewById(R.id.tvMyReviewDate);
        tvMyReviewText = findViewById(R.id.tvMyReviewText);
        ratingMyReview = findViewById(R.id.ratingMyReview);

        // 전달값
        poster = getIntent().getStringExtra("poster");
        title = getIntent().getStringExtra("title");
        String subtitle = getIntent().getStringExtra("subtitle");
        String voteAvg = getIntent().getStringExtra("vote_average");
        String releaseDate = getIntent().getStringExtra("release_date");
        String overview = getIntent().getStringExtra("overview");

        // 화면 반영
        tvTitle.setText(title);
        tvSubtitle.setText(subtitle);
        tvavgscore.setText(voteAvg);
        release_date.setText(releaseDate);
        tvsum.setText(overview);

        Glide.with(this)
                .load("https://image.tmdb.org/t/p/w500" + poster)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(imgPoster);

        btnClose.setOnClickListener(v -> finish());

        // 리뷰 작성 이동
        btnRecord.setOnClickListener(v -> {
            Intent i = new Intent(this, ReviewWriteActivity.class);
            i.putExtra("title", title);
            i.putExtra("poster", poster);
            i.putExtra("overview", getIntent().getStringExtra("overview"));
            i.putExtra("release_date", getIntent().getStringExtra("release_date"));
            i.putExtra("vote_average", getIntent().getStringExtra("vote_average"));

            reviewLauncher.launch(i);
        });

        // 최초 리뷰 로딩
        loadMyReview(title);
    }

    protected void onResume() {
        super.onResume();
        loadMyReview(title);  //  즉시 반영의 핵심
    }




    // 내가 작성한 리뷰 불러오기

    private void loadMyReview(String title) {

        String currentTitle = getIntent().getStringExtra("title");

        new Thread(() -> {

            ReviewEntity review = AppDatabase.getInstance(this)
                    .reviewDao()
                    .getReviewByTitle(currentTitle);

            runOnUiThread(() -> {

                if (review != null) {

                    layoutMyReview.setVisibility(View.VISIBLE);
                    tvfeel1.setVisibility(View.GONE);

                    tvMyReviewDate.setText(review.watchedDate);
                    tvMyReviewText.setText(review.reviewText);
                    ratingMyReview.setRating(review.rating);

                    if (review.overview != null) {
                        tvsum.setText(review.overview);
                    }
                    if (review.releaseDate != null) {
                        release_date.setText(review.releaseDate);
                    }
                    // voteAverage는 숫자(float)라서 문자열로 바꿔서 넣어야 합니다.
                    tvavgscore.setText(String.valueOf(review.voteAverage));

                } else {

                    layoutMyReview.setVisibility(View.GONE);
                    tvfeel1.setVisibility(View.VISIBLE);
                }
            });

        }).start();



    }

}