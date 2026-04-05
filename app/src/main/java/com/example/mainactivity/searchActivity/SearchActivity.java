package com.example.mainactivity.searchActivity;

import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Color;
import android.os.Bundle;

import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.widget.SearchView;

import com.example.mainactivity.R;
import com.example.mainactivity.model.TmdbItem;
import com.example.mainactivity.model.TmdbResponse;
import com.example.mainactivity.network.RetrofitClient;
import com.example.mainactivity.network.TmdbApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {


    private SearchView searchView;
    private RecyclerView recyclerSearch;
    private SearchAdapter adapter;
    private List<TmdbItem> itemList = new ArrayList<>();


    private final String API_KEY = "6b6d27f467b37391d89c663d4741bed0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);


        searchView = findViewById(R.id.searchView);
        recyclerSearch = findViewById(R.id.recyclerSearch);

        adapter = new SearchAdapter(itemList, this);
        recyclerSearch.setLayoutManager(new LinearLayoutManager(this));
        recyclerSearch.setAdapter(adapter);


        searchView.setIconified(false);             // 아이콘 형태(돋보기)로 축소 금지
        searchView.setIconifiedByDefault(false);    // 기본 아이콘 모드 비활성화
        searchView.clearFocus();                    // 자동 포커스 방지 (키보드 자동 오픈 막음)
        searchView.setQueryHint("영화/드라마 검색");


        // SearchView 내부 글자 & 아이콘 색상 커스텀


        EditText searchEditText = searchView.findViewById(
                androidx.appcompat.R.id.search_src_text);

        searchEditText.setTextColor(Color.WHITE);       // 입력 글씨 하얀색
        searchEditText.setHintTextColor(Color.GRAY);    // 힌트 회색

        // 검색 아이콘 색상 변경
        ImageView searchIcon = searchView.findViewById(
                androidx.appcompat.R.id.search_mag_icon);
        searchIcon.setColorFilter(Color.WHITE);

        // X(삭제) 아이콘 색상 변경
        ImageView closeIcon = searchView.findViewById(
                androidx.appcompat.R.id.search_close_btn);
        closeIcon.setColorFilter(Color.WHITE);


        // 검색 실행 리스너

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchAll(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false; // 실시간 검색 원하면 여기에도 searchAll(newText)
            }
        });


    }



    //  영화 + tvseries 통합 검색 함수

    private void searchAll(String query) {

        TmdbApiService api = RetrofitClient.getClient().create(TmdbApiService.class);

        itemList.clear();

        // 영화 검색 요청
        api.searchMovie(API_KEY, query, "ko-KR").enqueue(new Callback<TmdbResponse>() {
            @Override
            public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (TmdbItem item : response.body().results) {
                        item.media_type = "movie";
                        itemList.add(item);
                    }
                    adapter.notifyDataSetChanged();
                }
            }
            @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
        });

        // 드라마 검색 요청
        api.searchTv(API_KEY, query, "ko-KR").enqueue(new Callback<TmdbResponse>() {
            @Override
            public void onResponse(Call<TmdbResponse> call, Response<TmdbResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (TmdbItem item : response.body().results) {
                        item.media_type = "tv";
                        itemList.add(item);
                    }
                    adapter.notifyDataSetChanged();
                }
            }
            @Override public void onFailure(Call<TmdbResponse> call, Throwable t) {}
        });


    }
}

