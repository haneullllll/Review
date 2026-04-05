

package com.example.mainactivity.model;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface ReviewDao {

    // 1) 리뷰 저장
    @Insert
    void insertReview(ReviewEntity review);

    // 2) 전체 리뷰 가져오기
    @Query("SELECT * FROM reviews ORDER BY id DESC")
    LiveData<List<ReviewEntity>> getAllReviews();

    // 3) 리뷰 삭제 (옵션)
    @Query("DELETE FROM reviews WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM reviews WHERE title = :title LIMIT 1")
    ReviewEntity getReviewByTitle(String title);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(ReviewEntity review);

}
