package com.example.mainactivity.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mainactivity.R;
import com.example.mainactivity.ReviewListAdapter;
import com.example.mainactivity.model.AppDatabase;
import com.example.mainactivity.model.ReviewEntity;
import com.example.mainactivity.model.ReviewViewModel;
import com.example.mainactivity.searchActivity.SearchActivity;

import java.util.List;

public class ReviewListFragment extends Fragment {

    private RecyclerView recyclerViewMyList;
    private LinearLayout layoutEmptyState;
    private FrameLayout btnAdd;
    private LinearLayout searchBar;
    private ReviewListAdapter adapter;
    private ReviewViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_review_list, container, false);


        recyclerViewMyList = view.findViewById(R.id.recyclerViewMyList);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        searchBar = view.findViewById(R.id.searchBar);
        btnAdd = view.findViewById(R.id.btnAddReview);

        // RecyclerView 설정 (3칸 그리드)
        recyclerViewMyList.setLayoutManager(new GridLayoutManager(getContext(), 3));
        adapter = new ReviewListAdapter(getContext());
        recyclerViewMyList.setAdapter(adapter);

        // 검색창 클릭 → SearchActivity 이동
        searchBar.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SearchActivity.class);
            startActivity(intent);
        });

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SearchActivity.class);
            startActivity(intent);
        });

        // ViewModel 연결 (자동 업데이트 핵심)
        viewModel = new ViewModelProvider(this).get(ReviewViewModel.class);

        // LiveData 관찰 → 자동 업데이트
        viewModel.getAllReviews().observe(getViewLifecycleOwner(), reviews -> {

            if (reviews == null || reviews.isEmpty()) {
                layoutEmptyState.setVisibility(View.VISIBLE);
                recyclerViewMyList.setVisibility(View.GONE);
            } else {
                layoutEmptyState.setVisibility(View.GONE);
                recyclerViewMyList.setVisibility(View.VISIBLE);

                adapter.setReviews(reviews);  // 리뷰 목록 갱신
            }
        });
        return view;
    }
}

