package com.example.mainactivity.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class ReviewViewModel extends AndroidViewModel {

    private final ReviewDao reviewDao;
    private final LiveData<List<ReviewEntity>> allReviews;

    public ReviewViewModel(@NonNull Application application) {
        super(application);

        AppDatabase db = AppDatabase.getInstance(application); //db와 소통준비
        reviewDao = db.reviewDao();

        // 전체 리뷰 LiveData 가져오기
        allReviews = reviewDao.getAllReviews();
    }

    public LiveData<List<ReviewEntity>> getAllReviews() {
        return allReviews;
    }


    // 리뷰 저장
    public void insert(ReviewEntity review) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            reviewDao.insertReview(review);
        });
    }

    // 리뷰 삭제
    public void delete(int id) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            reviewDao.deleteById(id);
        });
    }
}