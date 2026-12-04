package com.example.coloroslauncher;

import android.app.AlertDialog;
import android.content.ComponentName;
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
            if (pi.activities == null || pi.activities.length == 0) {
                toast("该应用没有可启动的组件");
                return;
            }
            ActivityInfo target = pickActivity(pi);
            launchViaRoot(app.packageName + "/" + target.name, app.label);
        } catch (Exception e) {
            toast("无法启动：" + e.getMessage());
        }
    }

    /** 优先选已导出的 Activity，否则取第一个（root 下可启动非导出组件） */
    private ActivityInfo pickActivity(PackageInfo pi) {
        for (ActivityInfo ai : pi.activities) {
            if (ai.exported) return ai;
        }
        return pi.activities[0];
    }

    /** 通过 root 的 am start 拉起组件 */
    private void launchViaRoot(String component, String label) {
        new Thread(() -> {
            String out = RootShell.exec("am start -n " + component);
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (out == null) {
                    toast("启动失败：未获取 root 权限");
                } else if (out.contains("Error") || out.contains("error") || out.contains("Exception")) {
                    toast("启动失败：" + out);
                } else {
                    toast("已启动 " + label);
                }
            });
        }).start();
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
            launchViaRoot(cn.getPackageName() + "/" + cn.getClassName(), spec);
        } catch (Exception e) {
            toast("无法启动：" + e.getMessage());
        }
    }

    private void toast(String msg) {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
