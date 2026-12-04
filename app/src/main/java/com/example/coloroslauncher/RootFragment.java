package com.example.coloroslauncher;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RootFragment extends Fragment {

    private static final int TYPE_GET = 0;
    private static final int TYPE_PUT = 1;
    private static final int TYPE_AM = 2;
    private static final int TYPE_PM_ENABLE = 3;
    private static final int TYPE_PM_DISABLE = 4;
    private static final int TYPE_CUSTOM = 5;

    private TextView statusText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_root, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        statusText = view.findViewById(R.id.root_status);
        view.findViewById(R.id.recheck).setOnClickListener(v -> checkRoot());
        checkRoot();

        RecyclerView list = view.findViewById(R.id.root_list);
        list.setLayoutManager(new LinearLayoutManager(getContext()));
        list.setAdapter(new RootAdapter(buildActions(), this::onAction));

        ViewCompat.setOnApplyWindowInsetsListener(list, (v, insets) -> {
            int bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(0, 0, 0, bottom);
            return insets;
        });
    }

    private void checkRoot() {
        statusText.setText("检测 root 中…");
        new Thread(() -> {
            boolean ok = RootShell.isRootAvailable();
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> statusText.setText(
                    ok ? "已获取 root 权限 (uid=0)" : "未检测到 root（su 不可用或无权限）"));
        }).start();
    }

    private List<RootAction> buildActions() {
        List<RootAction> list = new ArrayList<>();
        list.add(new RootAction("查询设置值 (settings get)", "读取 global/system/secure 中的隐藏设置项", TYPE_GET));
        list.add(new RootAction("修改设置值 (settings put)", "写入/切换隐藏设置项", TYPE_PUT));
        list.add(new RootAction("启动未导出组件 (am start)", "强制启动未导出的 Activity/Service", TYPE_AM));
        list.add(new RootAction("启用组件 (pm enable)", "启用默认停用的系统组件", TYPE_PM_ENABLE));
        list.add(new RootAction("禁用组件 (pm disable)", "禁用系统组件", TYPE_PM_DISABLE));
        list.add(new RootAction("自定义 Root 命令", "执行任意 root shell 命令", TYPE_CUSTOM));
        return list;
    }

    private void onAction(RootAction action) {
        switch (action.type) {
            case TYPE_GET:
                prompt("查询设置值", new String[]{"命名空间 (global/system/secure)", "设置键 key"},
                        v -> run("settings get " + v[0] + " " + v[1], "查询结果"));
                break;
            case TYPE_PUT:
                prompt("修改设置值", new String[]{"命名空间 (global/system/secure)", "设置键 key", "设置值 value"},
                        v -> run("settings put " + v[0] + " " + v[1] + " " + v[2], "修改结果"));
                break;
            case TYPE_AM:
                prompt("启动组件", new String[]{"包名/类名（如 com.android.settings/.Settings）"},
                        v -> run("am start -n " + v[0], "启动结果"));
                break;
            case TYPE_PM_ENABLE:
                prompt("启用组件", new String[]{"包名 或 包名/组件"},
                        v -> run("pm enable --user 0 " + v[0], "启用结果"));
                break;
            case TYPE_PM_DISABLE:
                prompt("禁用组件", new String[]{"包名 或 包名/组件"},
                        v -> run("pm disable --user 0 " + v[0], "禁用结果"));
                break;
            case TYPE_CUSTOM:
                prompt("自定义命令", new String[]{"Root 命令"},
                        v -> run(v[0], "执行结果"));
                break;
        }
    }

    private void prompt(String title, String[] hints, FieldCallback callback) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 0);
        List<EditText> edits = new ArrayList<>();
        for (String hint : hints) {
            EditText et = new EditText(getContext());
            et.setHint(hint);
            et.setSingleLine(true);
            layout.addView(et);
            edits.add(et);
        }
        new AlertDialog.Builder(getContext())
                .setTitle(title)
                .setView(layout)
                .setPositiveButton("执行", (dialog, which) -> {
                    String[] values = new String[edits.size()];
                    for (int i = 0; i < edits.size(); i++) {
                        values[i] = edits.get(i).getText().toString().trim();
                    }
                    callback.onInput(values);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void run(String command, String title) {
        new Thread(() -> {
            String out = RootShell.exec(command);
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> showResult(title, out));
        }).start();
    }

    private void showResult(String title, String output) {
        TextView tv = new TextView(getContext());
        tv.setText(output == null
                ? "执行失败：未获取 root 权限或命令出错"
                : (output.isEmpty() ? "(无输出)" : output));
        tv.setTextIsSelectable(true);
        tv.setPadding(48, 32, 48, 32);
        ScrollView sv = new ScrollView(getContext());
        sv.addView(tv);
        new AlertDialog.Builder(getContext())
                .setTitle(title)
                .setView(sv)
                .setPositiveButton("关闭", null)
                .show();
    }

    interface FieldCallback {
        void onInput(String[] values);
    }

    static class RootAction {
        final String title;
        final String desc;
        final int type;

        RootAction(String title, String desc, int type) {
            this.title = title;
            this.desc = desc;
            this.type = type;
        }
    }

    static class RootAdapter extends RecyclerView.Adapter<RootAdapter.Holder> {
        interface OnActionClick {
            void onClick(RootAction action);
        }

        private final List<RootAction> actions;
        private final OnActionClick listener;

        RootAdapter(List<RootAction> actions, OnActionClick listener) {
            this.actions = actions;
            this.listener = listener;
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_settings, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            RootAction action = actions.get(position);
            holder.title.setText(action.title);
            holder.desc.setText(action.desc);
            holder.itemView.setOnClickListener(v -> listener.onClick(action));
        }

        @Override
        public int getItemCount() {
            return actions.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView title;
            final TextView desc;

            Holder(@NonNull View itemView) {
                super(itemView);
                title = itemView.findViewById(R.id.title);
                desc = itemView.findViewById(R.id.desc);
            }
        }
    }
}
