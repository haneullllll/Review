package com.example.mainactivity.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static Retrofit retrofit;
    private static final String BASE_URL = "https://api.themoviedb.org/3/";

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create()) // json -> java 변환
                    .build();
        }
        return retrofit;
    }

    public static TmdbApiService getSearchApi() {
        return getClient().create(TmdbApiService.class);
    }

    public static TmdbRankingApi getRankingApi() {
        return getClient().create(TmdbRankingApi.class);
    }
}

