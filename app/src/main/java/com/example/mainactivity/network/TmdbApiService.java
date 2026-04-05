package com.example.mainactivity.network;

import com.example.mainactivity.model.TmdbResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TmdbApiService {

    // 영화 검색
    @GET("search/movie")
    Call<TmdbResponse> searchMovie(
            @Query("api_key") String apiKey,
            @Query("query") String query,
            @Query("language") String lang

    );

    // tv시리즈 검색
    @GET("search/tv")
    Call<TmdbResponse> searchTv(
            @Query("api_key") String apiKey,
            @Query("query") String query,
            @Query("language") String lang
    );
}
