package com.example.coloroslauncher;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.color.DynamicColors;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Material You：Android 12+ 自动适配系统/壁纸主题色，低版本回退到内置色板
        DynamicColors.applyToActivitiesIfAvailable(getApplication());
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        ViewPager2 pager = findViewById(R.id.pager);
        TabLayout tabs = findViewById(R.id.tabs);
        pager.setAdapter(new MainPagerAdapter(this));

        new TabLayoutMediator(tabs, pager, (tab, position) -> {
            if (position == 0) {
                tab.setText(R.string.tab_settings);
            } else if (position == 1) {
                tab.setText(R.string.tab_hidden);
            } else {
                tab.setText(R.string.tab_root);
            }
        }).attach();
    }
}
