package com.example.coloroslauncher;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<SettingsItem> items = SettingsData.build();
        RecyclerView list = view.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(getContext()));
        list.setAdapter(new SettingsAdapter(items, this::launch));

        ViewCompat.setOnApplyWindowInsetsListener(list, (v, insets) -> {
            int bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(0, 0, 0, bottom);
            return insets;
        });
    }

    private void launch(SettingsItem item) {
        if (item.launchPackage != null) {
            Intent i = getContext().getPackageManager().getLaunchIntentForPackage(item.launchPackage);
            if (i == null) {
                toast("未找到应用：" + item.launchPackage);
                return;
            }
            safeStart(i);
            return;
        }

        if (item.packageMode != SettingsItem.PM_NONE) {
            askPackage(item);
            return;
        }

        safeStart(new Intent(item.intent));
    }

    private void askPackage(SettingsItem item) {
        final EditText input = new EditText(getContext());
        input.setHint("请输入应用包名，如 com.android.settings");

        new AlertDialog.Builder(getContext())
                .setTitle(item.title)
                .setView(input)
                .setPositiveButton("打开", (dialog, which) -> {
                    String pkg = input.getText().toString().trim();
                    if (pkg.isEmpty()) {
                        toast("包名不能为空");
                        return;
                    }
                    Intent i = new Intent(item.intent);
                    switch (item.packageMode) {
                        case SettingsItem.PM_DATA:
                            i.setData(Uri.parse("package:" + pkg));
                            break;
                        case SettingsItem.PM_APP_PACKAGE:
                            i.putExtra(Settings.EXTRA_APP_PACKAGE, pkg);
                            break;
                    }
                    safeStart(i);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void safeStart(Intent i) {
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            toast("当前设备不支持该设置项");
        } catch (Exception e) {
            toast("无法打开：" + e.getMessage());
        }
    }

    private void toast(String msg) {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
