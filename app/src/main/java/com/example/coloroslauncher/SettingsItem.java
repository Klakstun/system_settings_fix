package com.example.coloroslauncher;

import android.content.Intent;

/**
 * 一个设置项。既可以是分组标题（isHeader），也可以是可点击的设置入口。
 */
public class SettingsItem {

    /** 不需要额外参数 */
    public static final int PM_NONE = 0;
    /** 需要包名：intent.setData("package:" + pkg) */
    public static final int PM_DATA = 1;
    /** 需要包名：intent.putExtra(Settings.EXTRA_APP_PACKAGE, pkg) */
    public static final int PM_APP_PACKAGE = 2;

    public String category;
    public String title;
    public String desc;
    public Intent intent;
    public boolean isHeader;
    public int packageMode = PM_NONE;
    /** 若非空，则通过 getLaunchIntentForPackage 拉起该应用 */
    public String launchPackage;
}
