package com.example.coloroslauncher;

import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HiddenAppsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hidden_apps, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<HiddenApp> apps = scanHiddenApps();
        RecyclerView list = view.findViewById(R.id.hidden_list);
        list.setLayoutManager(new LinearLayoutManager(getContext()));
        list.setAdapter(new HiddenAppAdapter(apps, this::launch));

        TextView hint = view.findViewById(R.id.hint);
        hint.setText(getString(R.string.hidden_hint) + "（共 " + apps.size() + " 个）");

        view.findViewById(R.id.manual).setOnClickListener(v -> askManualLaunch());

        ViewCompat.setOnApplyWindowInsetsListener(list, (v, insets) -> {
            int bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(0, 0, 0, bottom);
            return insets;
        });
    }

    private List<HiddenApp> scanHiddenApps() {
        List<HiddenApp> result = new ArrayList<>();
        PackageManager pm = getContext().getPackageManager();
        for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
            boolean isSystem = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            if (!isSystem) continue;
            if (pm.getLaunchIntentForPackage(ai.packageName) != null) continue;
            result.add(new HiddenApp(ai.loadLabel(pm).toString(), ai.packageName));
        }
        return result;
    }

    private void launch(HiddenApp app) {
        PackageManager pm = getContext().getPackageManager();
        try {
            PackageInfo pi = pm.getPackageInfo(app.packageName, PackageManager.GET_ACTIVITIES);
            if (pi.activities != null) {
                for (ActivityInfo ai : pi.activities) {
                    if (ai.exported) {
                        Intent i = new Intent();
                        i.setComponent(new ComponentName(app.packageName, ai.name));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                        return;
                    }
                }
            }
            toast("未找到可启动的界面");
        } catch (Exception e) {
            toast("无法启动：" + e.getMessage());
        }
    }

    private void askManualLaunch() {
        final EditText input = new EditText(getContext());
        input.setHint("包名/类名，如 com.android.settings/.Settings");
        new AlertDialog.Builder(getContext())
                .setTitle("手动启动组件")
                .setView(input)
                .setPositiveButton("启动", (dialog, which) -> {
                    String spec = input.getText().toString().trim();
                    if (spec.isEmpty()) {
                        toast("请输入包名/类名");
                        return;
                    }
                    manualLaunch(spec);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void manualLaunch(String spec) {
        try {
            ComponentName cn;
            if (spec.contains("/")) {
                String[] parts = spec.split("/", 2);
                String pkg = parts[0];
                String cls = parts[1];
                if (cls.startsWith(".")) {
                    cls = pkg + cls;
                }
                cn = new ComponentName(pkg, cls);
            } else {
                PackageManager pm = getContext().getPackageManager();
                PackageInfo pi = pm.getPackageInfo(spec, PackageManager.GET_ACTIVITIES);
                ActivityInfo found = null;
                if (pi.activities != null) {
                    for (ActivityInfo ai : pi.activities) {
                        if (ai.exported) {
                            found = ai;
                            break;
                        }
                    }
                }
                if (found == null) {
                    toast("未找到可启动的组件");
                    return;
                }
                cn = new ComponentName(spec, found.name);
            }
            Intent i = new Intent();
            i.setComponent(cn);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            toast("无法启动：" + e.getMessage());
        }
    }

    private void toast(String msg) {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
