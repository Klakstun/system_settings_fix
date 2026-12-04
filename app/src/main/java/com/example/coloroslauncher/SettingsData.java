package com.example.coloroslauncher;

import android.content.Intent;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;

/**
 * 汇总 Android 原生设置项（Settings.ACTION_*）以及部分 ColorOS 专属入口。
 * 所有条目在 ColorOS 15 上会被系统原生解析到对应设置界面。
 *
 * 说明：部分 action 在 Android 15 的公开 SDK 中已被移除/改为 @hide，
 * 这里直接使用其系统注册的 action 字符串，以保证在 ColorOS 15 上仍然可用；
 * 若设备不支持，点击时会友好提示。
 */
public class SettingsData {

    public static List<SettingsItem> build() {
        List<SettingsItem> list = new ArrayList<>();

        header(list, "网络与连接");
        action(list, "主设置", Settings.ACTION_SETTINGS);
        action(list, "无线和网络", Settings.ACTION_WIRELESS_SETTINGS);
        action(list, "Wi-Fi", Settings.ACTION_WIFI_SETTINGS);
        action(list, "Wi-Fi IP 设置", Settings.ACTION_WIFI_IP_SETTINGS);
        action(list, "Wi-Fi 添加网络", "android.settings.WIFI_ADD_NETWORKS");
        action(list, "蓝牙", Settings.ACTION_BLUETOOTH_SETTINGS);
        action(list, "蓝牙配对", "android.settings.BLUETOOTH_PAIRING_SETTINGS");
        action(list, "飞行模式", Settings.ACTION_AIRPLANE_MODE_SETTINGS);
        action(list, "移动网络 / 运营商", Settings.ACTION_NETWORK_OPERATOR_SETTINGS);
        action(list, "数据漫游", Settings.ACTION_DATA_ROAMING_SETTINGS);
        action(list, "数据使用量", Settings.ACTION_DATA_USAGE_SETTINGS);
        action(list, "接入点名称 (APN)", Settings.ACTION_APN_SETTINGS);
        action(list, "VPN", Settings.ACTION_VPN_SETTINGS);
        action(list, "私有 DNS", "android.settings.PRIVATE_DNS_SETTINGS");
        action(list, "NFC", Settings.ACTION_NFC_SETTINGS);
        action(list, "NFC 触碰付款", Settings.ACTION_NFC_PAYMENT_SETTINGS);
        action(list, "Android Beam (NFC 分享)", Settings.ACTION_NFCSHARING_SETTINGS);
        action(list, "投屏 / 投射", Settings.ACTION_CAST_SETTINGS);
        action(list, "网络共享与便携热点", "android.settings.TETHER_PROVISIONING_UI_SETTINGS");
        action(list, "附近设备配对", "android.settings.DEVICE_PAIRING_SETTINGS");

        header(list, "显示与声音");
        action(list, "显示", Settings.ACTION_DISPLAY_SETTINGS);
        action(list, "声音与振动", Settings.ACTION_SOUND_SETTINGS);
        action(list, "音量控制", "android.settings.VOLUME_CONTROL_SETTINGS");
        action(list, "勿扰模式", Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS);
        action(list, "勿扰模式访问", Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
        action(list, "免打扰条件提供者", Settings.ACTION_CONDITION_PROVIDER_SETTINGS);
        action(list, "屏保 / 休眠", Settings.ACTION_DREAM_SETTINGS);
        action(list, "护眼模式 / 夜间显示", "android.settings.NIGHT_DISPLAY_SETTINGS");
        action(list, "色彩模式", "android.settings.COLOR_MODE_SETTINGS");
        action(list, "字体大小", "android.settings.FONT_SIZE_SETTINGS");

        header(list, "应用与通知");
        action(list, "应用管理", Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
        action(list, "所有应用", Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS);
        pkgData(list, "应用详情", Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        action(list, "默认应用", Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS);
        action(list, "打开链接 / 已验证链接", "android.settings.MANAGE_DOMAIN_URLS");
        action(list, "通知管理", Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS);
        pkgExtra(list, "应用通知", Settings.ACTION_APP_NOTIFICATION_SETTINGS);
        action(list, "通知使用权", Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
        action(list, "通知助手", "android.settings.NOTIFICATION_ASSISTANT_SETTINGS");
        action(list, "画中画", "android.settings.PICTURE_IN_PICTURE_SETTINGS");
        action(list, "应用搜索", "android.settings.APP_SEARCH_SETTINGS");

        header(list, "权限与安全");
        action(list, "未知来源应用安装", Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
        pkgData(list, "所有文件访问权限", Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
        action(list, "悬浮窗权限", Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
        action(list, "修改系统设置", Settings.ACTION_MANAGE_WRITE_SETTINGS);
        pkgData(list, "精确闹钟权限", "android.settings.REQUEST_SCHEDULE_EXACT_ALARM");
        action(list, "设备管理器", "android.settings.MANAGE_DEVICE_ADMINS");
        action(list, "安全", Settings.ACTION_SECURITY_SETTINGS);
        action(list, "隐私", Settings.ACTION_PRIVACY_SETTINGS);
        action(list, "位置信息", Settings.ACTION_LOCATION_SOURCE_SETTINGS);
        action(list, "指纹注册", Settings.ACTION_FINGERPRINT_ENROLL);
        action(list, "人脸注册", "android.settings.FACE_ENROLL");
        action(list, "生物识别注册", Settings.ACTION_BIOMETRIC_ENROLL);

        header(list, "账户与同步");
        action(list, "同步设置", Settings.ACTION_SYNC_SETTINGS);
        action(list, "添加账户", Settings.ACTION_ADD_ACCOUNT);
        action(list, "多用户", "android.settings.USER_SETTINGS");

        header(list, "电池与存储");
        action(list, "电池", Settings.ACTION_BATTERY_SAVER_SETTINGS);
        action(list, "电池优化", Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
        pkgData(list, "请求忽略电池优化", Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
        action(list, "内部存储", Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
        action(list, "存储卡", Settings.ACTION_MEMORY_CARD_SETTINGS);
        action(list, "应用使用情况", Settings.ACTION_APP_USAGE_SETTINGS);
        action(list, "使用情况访问", Settings.ACTION_USAGE_ACCESS_SETTINGS);

        header(list, "语言与输入");
        action(list, "语言与地区", Settings.ACTION_LOCALE_SETTINGS);
        action(list, "输入法", Settings.ACTION_INPUT_METHOD_SETTINGS);
        action(list, "输入法子类型", Settings.ACTION_INPUT_METHOD_SUBTYPE_SETTINGS);
        action(list, "物理键盘", Settings.ACTION_HARD_KEYBOARD_SETTINGS);
        action(list, "用户词典", Settings.ACTION_USER_DICTIONARY_SETTINGS);
        action(list, "语音输入", Settings.ACTION_VOICE_INPUT_SETTINGS);

        header(list, "无障碍");
        action(list, "无障碍", Settings.ACTION_ACCESSIBILITY_SETTINGS);
        action(list, "无障碍详情", "android.settings.ACCESSIBILITY_DETAILS_SETTINGS");
        action(list, "字幕", Settings.ACTION_CAPTIONING_SETTINGS);
        action(list, "打印", Settings.ACTION_PRINT_SETTINGS);

        header(list, "系统与关于");
        action(list, "日期与时间", Settings.ACTION_DATE_SETTINGS);
        action(list, "主屏幕", Settings.ACTION_HOME_SETTINGS);
        action(list, "手势", "android.settings.GESTURE_SETTINGS");
        action(list, "系统更新", "android.settings.SYSTEM_UPDATE_SETTINGS");
        action(list, "设备名称", "android.settings.DEVICE_NAME");
        action(list, "快速启动", Settings.ACTION_QUICK_LAUNCH_SETTINGS);
        action(list, "WebView 实现", Settings.ACTION_WEBVIEW_SETTINGS);
        action(list, "钱包", Settings.ACTION_QUICK_ACCESS_WALLET_SETTINGS);
        action(list, "开发者选项", Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
        action(list, "无线调试", "android.settings.WIRELESS_DEBUGGING_SETTINGS");
        action(list, "关于设备", Settings.ACTION_DEVICE_INFO_SETTINGS);
        action(list, "设置搜索", Settings.ACTION_SEARCH_SETTINGS);

        header(list, "快捷面板 (Android 10+)");
        action(list, "网络连接面板", Settings.Panel.ACTION_INTERNET_CONNECTIVITY);
        action(list, "Wi-Fi 面板", Settings.Panel.ACTION_WIFI);
        action(list, "音量面板", Settings.Panel.ACTION_VOLUME);
        action(list, "NFC 面板", Settings.Panel.ACTION_NFC);

        header(list, "ColorOS 专属 (OPPO)");
        launchPkg(list, "ColorOS 设置", "com.coloros.settings");
        launchPkg(list, "OPPO 设置 (备用入口)", "com.oppo.settings");
        launchPkg(list, "手机管家 / 安全中心", "com.coloros.safecenter");
        launchPkg(list, "备份与恢复", "com.coloros.backuprestore");
        launchPkg(list, "文件管理", "com.coloros.filemanager");

        return list;
    }

    private static void header(List<SettingsItem> list, String category) {
        SettingsItem it = new SettingsItem();
        it.isHeader = true;
        it.category = category;
        list.add(it);
    }

    private static void action(List<SettingsItem> list, String title, String action) {
        SettingsItem it = new SettingsItem();
        it.title = title;
        it.desc = action;
        it.intent = new Intent(action);
        list.add(it);
    }

    private static void pkgData(List<SettingsItem> list, String title, String action) {
        SettingsItem it = new SettingsItem();
        it.title = title;
        it.desc = action + "（点击后输入包名）";
        it.intent = new Intent(action);
        it.packageMode = SettingsItem.PM_DATA;
        list.add(it);
    }

    private static void pkgExtra(List<SettingsItem> list, String title, String action) {
        SettingsItem it = new SettingsItem();
        it.title = title;
        it.desc = action + "（点击后输入包名）";
        it.intent = new Intent(action);
        it.packageMode = SettingsItem.PM_APP_PACKAGE;
        list.add(it);
    }

    private static void launchPkg(List<SettingsItem> list, String title, String pkg) {
        SettingsItem it = new SettingsItem();
        it.title = title;
        it.desc = pkg;
        it.launchPackage = pkg;
        list.add(it);
    }
}
