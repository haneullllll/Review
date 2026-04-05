package com.example.mainactivity.Fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mainactivity.R;
import com.example.mainactivity.Ranking.RankingAdapter;
import com.example.mainactivity.model.TmdbItem;
import com.example.mainactivity.model.TmdbResponse;
import com.example.mainactivity.network.RetrofitClient;
import com.example.mainactivity.network.TmdbRankingApi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RankingFragment extends Fragment {

    private static final String API_KEY = "6b6d27f467b37391d89c663d4741bed0";

    // 상단 탭
    private CardView cvTabKR, cvTabGlobal, cvTabTopRate;
    private TextView tvTabKR, tvTabGlobal, tvTabTopRate;

    // 하단 필터
    private CardView cvMovie, cvDrama, cvEvery;
    private TextView tvMovie, tvDrama, tvEvery;

    // 리스트 묶음
    private List<CardView> topCards;
    private List<TextView> topTexts;
    private List<CardView> filterCards;
    private List<TextView> filterTexts;

    // RecyclerView
    private RecyclerView rvRanking;
    private RankingAdapter adapter;

    // 현재 선택값 저장
    private String currentRegion = "KR";     // KR / GLOBAL / TOP
    private String currentFilter = "MOVIE";  // MOVIE / DRAMA / EVERY

    // 영화, 드라마 리스트 저장소
    private List<TmdbItem> movieList = new ArrayList<>();
    private List<TmdbItem> tvList = new ArrayList<>();

    public RankingFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_ranking, container, false);

        // 탭 연결
        cvTabKR = v.findViewById(R.id.cv_tab_kr);
        cvTabGlobal = v.findViewById(R.id.cv_tab_global);
        cvTabTopRate = v.findViewById(R.id.cv_tab_Toprate);

        tvTabKR = v.findViewById(R.id.tv_tab_kr);
        tvTabGlobal = v.findViewById(R.id.tv_tab_global);
        tvTabTopRate = v.findViewById(R.id.tv_tab_Toprate);

        topCards = Arrays.asList(cvTabKR, cvTabGlobal, cvTabTopRate);
        topTexts = Arrays.asList(tvTabKR, tvTabGlobal, tvTabTopRate);

        // 필터 연결
        cvMovie = v.findViewById(R.id.cv_filter_movie);
        cvDrama = v.findViewById(R.id.cv_filter_drama);
        cvEvery = v.findViewById(R.id.cv_filter_every);

        tvMovie = v.findViewById(R.id.tv_filter_movie);
        tvDrama = v.findViewById(R.id.tv_filter_drama);
        tvEvery = v.findViewById(R.id.tv_filter_every);

        filterCards = Arrays.asList(cvMovie, cvDrama, cvEvery);
        filterTexts = Arrays.asList(tvMovie, tvDrama, tvEvery);

        // Recycler 설정
        rvRanking = v.findViewById(R.id.recyclerRanking);
        adapter = new RankingAdapter(getContext());
        rvRanking.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRanking.setAdapter(adapter);

        // 기본 선택
        setActiveTab(cvTabKR, tvTabKR);
        setActiveFilter(cvMovie, tvMovie);

        // 첫 로딩
        loadRegionData();

        // 클릭 이벤트
        cvTabKR.setOnClickListener(vv -> {
            currentRegion = "KR";
            setActiveTab(cvTabKR, tvTabKR);
            loadRegionData();
        });

        cvTabGlobal.setOnClickListener(vv -> {
            currentRegion = "GLOBAL";
            setActiveTab(cvTabGlobal, tvTabGlobal);
            loadRegionData();
        });

        cvTabTopRate.setOnClickListener(vv -> {
            currentRegion = "TOP";
            setActiveTab(cvTabTopRate, tvTabTopRate);
            loadRegionData();
        });

        cvMovie.setOnClickListener(vv -> {
            currentFilter = "MOVIE";
            setActiveFilter(cvMovie, tvMovie);
            updateList();
        });

        cvDrama.setOnClickListener(vv -> {
            currentFilter = "DRAMA";
            setActiveFilter(cvDrama, tvDrama);
            updateList();
        });

        cvEvery.setOnClickListener(vv -> {
            currentFilter = "EVERY";
            setActiveFilter(cvEvery, tvEvery);
            updateList();
        });

        return v;
    }

    // ==============================================================
    // UI 선택 효과
    // ==============================================================
    private void setActiveTab(CardView selectedCard, TextView selectedText) {
        for (CardView c : topCards) c.setCardBackgroundColor(Color.TRANSPARENT);
        for (TextView t : topTexts) t.setTextColor(Color.parseColor("#666666"));

        selectedCard.setCardBackgroundColor(Color.parseColor("#121212"));
        selectedText.setTextColor(Color.parseColor("#FFB347"));
    }

    private void setActiveFilter(CardView selectedCard, TextView selectedText) {
        for (CardView c : filterCards) c.setCardBackgroundColor(Color.TRANSPARENT);
        for (TextView t : filterTexts) t.setTextColor(Color.parseColor("#666666"));

        selectedCard.setCardBackgroundColor(Color.parseColor("#121212"));
        selectedText.setTextColor(Color.parseColor("#FFB347"));
    }

    // ==============================================================
    //  지역 / 평점별 API 호출 통합
    // ==============================================================

    private void loadRegionData() {
        if (currentRegion.equals("KR")) loadKR();
        else if (currentRegion.equals("GLOBAL")) loadGlobal();
        else loadTopRate();
    }

    // -------------------- KR --------------------
    private void loadKR() {
        loadMovieKR();
        loadTvKR();
    }

    private void loadMovieKR() {
        RetrofitClient.getRankingApi()
                .getKoreanMovies(API_KEY, "ko-KR", "KR", "popularity.desc")
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> res) {
                        movieList = (res.body() != null) ? res.body().results : new ArrayList<>();
                        updateList();
                    }
                    @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
                });
    }

    private void loadTvKR() {
        RetrofitClient.getRankingApi()
                .getOnlyDramas(API_KEY, "ko-KR", 1, "popularity.desc","KR","18")
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> res) {
                        tvList = (res.body() != null) ? res.body().results : new ArrayList<>();
                        updateList();
                    }
                    @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
                });
    }

    // -------------------- GLOBAL --------------------
    private void loadGlobal() {
        loadMovieGlobal();
        loadTvGlobal();
    }

    private void loadMovieGlobal() {
        RetrofitClient.getRankingApi()
                .getPopularMovies(API_KEY, "ko-KR", 1)
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> res) {
                        movieList = (res.body() != null) ? res.body().results : new ArrayList<>();
                        updateList();
                    }
                    @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
                });
    }

    private void loadTvGlobal() {
        RetrofitClient.getRankingApi()
                .getPopularTv(API_KEY, "ko-KR", 1)
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> res) {
                        tvList = (res.body() != null) ? res.body().results : new ArrayList<>();
                        updateList();
                    }
                    @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
                });
    }

    // -------------------- TOP RATE --------------------
    private void loadTopRate() {
        loadTopMovie();
        loadTopTv();
    }

    private void loadTopMovie() {
        RetrofitClient.getRankingApi()
                .getTopRatedMovies(API_KEY, "ko-KR", 1)
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> res) {
                        movieList = (res.body() != null) ? res.body().results : new ArrayList<>();
                        updateList();
                    }
                    @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
                });
    }

    private void loadTopTv() {
        RetrofitClient.getRankingApi()
                .getTopRatedTv(API_KEY, "ko-KR", 1)
                .enqueue(new Callback<TmdbResponse>() {
                    @Override
                    public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> res) {
                        tvList = (res.body() != null) ? res.body().results : new ArrayList<>();
                        updateList();
                    }
                    @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
                });
    }

    // ==============================================================
    // 필터 업데이트 (MOVIE / DRAMA / EVERY)
    // ==============================================================

    private void updateList() {

        if (currentFilter.equals("MOVIE")) {
            adapter.setList(movieList);
            return;
        }

        if (currentFilter.equals("DRAMA")) {
            adapter.setList(tvList);
            return;
        }

        // 전체 병합 + 정렬(EVERY)
        List<TmdbItem> all = new ArrayList<>();
        all.addAll(movieList);
        all.addAll(tvList);

        Collections.sort(all, (a, b) -> Double.compare(b.popularity, a.popularity));

        adapter.setList(all);
    }
}
