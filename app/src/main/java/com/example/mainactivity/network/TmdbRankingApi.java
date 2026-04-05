package com.example.mainactivity.network;

import com.example.mainactivity.model.TmdbResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TmdbRankingApi {

    //  한국 인기 영화
    @GET("discover/movie")
    Call<TmdbResponse> getKoreanMovies(
            @Query("api_key") String apiKey,
            @Query("language") String language,
            @Query("with_origin_country") String region,
            @Query("sort_by") String sortBy
    );

    @GET("discover/tv")
    Call<TmdbResponse> getKoreanTV(
            @Query("api_key") String apiKey,
            @Query("language") String language,
            @Query("with_origin_country") String region,
            @Query("sort_by") String sort
    );


    // 글로벌 인기 영화
    @GET("movie/popular")
    Call<TmdbResponse> getPopularMovies(
            @Query("api_key") String apiKey,
            @Query("language") String lang,
            @Query("page") int page
    );



    // 인기 TV (드라마)
    @GET("tv/popular")
    Call<TmdbResponse> getPopularTv(
            @Query("api_key") String apiKey,
            @Query("language") String lang,
            @Query("page") int page
    );

    // Top Rated 영화
    @GET("movie/top_rated")
    Call<TmdbResponse> getTopRatedMovies(
            @Query("api_key") String apiKey,
            @Query("language") String lang,
            @Query("page") int page
    );

    // Top Rated 드라마
    @GET("tv/top_rated")
    Call<TmdbResponse> getTopRatedTv(
            @Query("api_key") String apiKey,
            @Query("language") String lang,
            @Query("page") int page
    );

    @GET("discover/tv")
    Call<TmdbResponse> getOnlyDramas(
            @Query("api_key") String apiKey,
            @Query("language") String language,
            @Query("page") int page,
            @Query("sort_by") String sortBy,
            @Query("with_origin_country") String region,
            @Query("with_genres") String genreId
    );
}
