package com.example.mainactivity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.mainactivity.model.AppDatabase;
import com.example.mainactivity.model.ReviewDao;
import com.example.mainactivity.model.ReviewEntity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ReviewWriteActivity extends AppCompatActivity {

    private ImageView imgPoster;
    private TextView tvTitle, tvDate;
    private EditText etReview;
    private RatingBar ratingBar;
    private Button btnSave;
    View rootView;

    private String poster, overview, releaseDate, voteAverageStr;
    private float tmbdRating = 0;
    private String title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_review);



        // Intent 데이터 받기
        title = getIntent().getStringExtra("title");
        poster = getIntent().getStringExtra("poster");
        overview = getIntent().getStringExtra("overview");
        releaseDate = getIntent().getStringExtra("release_date");
        voteAverageStr = getIntent().getStringExtra("vote_average");

        tmbdRating = 0;
        try {
            if(voteAverageStr != null) tmbdRating = Float.parseFloat(voteAverageStr);
        } catch (NumberFormatException e) {
            tmbdRating = 0;
        }


        imgPoster = findViewById(R.id.imgPoster);
        tvTitle = findViewById(R.id.tvTitle);
        tvDate = findViewById(R.id.tvDate);
        etReview = findViewById(R.id.etReview);
        ratingBar = findViewById(R.id.ratingBar);
        btnSave = findViewById(R.id.btnSave);

        // 포스터 표시
        Glide.with(this)
                .load("https://image.tmdb.org/t/p/w500" + poster)
                .into(imgPoster);

        // 제목 표시
        tvTitle.setText(title);

        // 날짜 기본값 = 오늘 날짜
        String today = new SimpleDateFormat("yyyy.MM.dd", Locale.getDefault())
                .format(new Date());
        tvDate.setText(today);


        //  DatePickerDialog 열기

        tvDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            DatePickerDialog dialog = new DatePickerDialog(
                    ReviewWriteActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        // 날짜 선택 후 적용
                        String selected = String.format(Locale.getDefault(),
                                "%04d.%02d.%02d", year, month + 1, dayOfMonth);
                        tvDate.setText(selected);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            dialog.show();
        });

        // 저장 버튼
        btnSave.setOnClickListener(v -> {

            String reviewText = etReview.getText().toString();
            float rating = ratingBar.getRating();
            String date = tvDate.getText().toString();

            if (reviewText.isEmpty()) {
                Toast.makeText(this, "리뷰를 입력해주세요!", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                ReviewDao dao = AppDatabase.getInstance(this).reviewDao();

                // 기존 리뷰 여부 확인
                ReviewEntity old = dao.getReviewByTitle(title);

                ReviewEntity review;

                if (old != null) {
                    // UPDATE 모드
                    review = old;
                } else {
                    // INSERT 모드
                    review = new ReviewEntity();
                }

                // 공통 데이터 입력
                review.title = title;
                review.poster = poster;
                review.reviewText = reviewText;
                review.rating = rating;
                review.watchedDate = date;
                review.overview = overview;
                review.releaseDate = releaseDate;
                review.voteAverage = tmbdRating;


                // 저장
                dao.insertOrUpdate(review);

                runOnUiThread(() -> {
                    // 1. 커스텀 레이아웃 가져오기
                    android.view.View layout = getLayoutInflater().inflate(R.layout.custom_toast, null);

                    // 2. 멘트 설정 (스케치 내용 반영)
                    TextView text = layout.findViewById(R.id.tvToastMsg);
                    text.setText("。리뷰저장이 완료됐어요 。");

                    // 3. 토스트 띄우기
                    Toast toast = new Toast(getApplicationContext());
                    toast.setDuration(Toast.LENGTH_SHORT);
                    toast.setView(layout);
                    toast.show();

                    setResult(RESULT_OK);
                    finish();
                });

            }).start();
        });

    }


}
