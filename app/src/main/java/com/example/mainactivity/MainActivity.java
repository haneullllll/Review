package com.example.mainactivity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;


import android.os.Bundle;
import android.view.View;
import androidx.core.graphics.Insets;
import com.example.mainactivity.Fragment.MoreFragment;
import com.example.mainactivity.Fragment.RankingFragment;
import com.example.mainactivity.Fragment.ReviewListFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;
    View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);


        //  앱 첫 실행 시 기본 Fragment 설정
        if (savedInstanceState == null) {
            replaceFragment(new ReviewListFragment());
        }

        //  BottomNavigation 선택 리스너 설정
        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();
            Fragment selected = null;

            if (id == R.id.menu_reviews) {
                selected = new ReviewListFragment();

            } else if (id == R.id.menu_ranking) {
                selected = new RankingFragment();

            } else if (id == R.id.menu_more) {
                selected = new MoreFragment();
            }

            if (selected != null) {
                replaceFragment(selected);
            }

            return true;
        });

    }

    //  Fragment 교체 메소드
    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_container, fragment)
                .commit();
    }




}
