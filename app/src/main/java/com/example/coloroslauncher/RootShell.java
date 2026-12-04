package com.example.coloroslauncher;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * 通过 su 执行 root 命令的工具类。
 * 用于读写非标准/隐藏的系统设置、启动未导出组件、启用禁用隐藏组件等。
 */
public class RootShell {

    /** 检测是否具备 root：su 可用且以 uid=0 运行 */
    public static boolean isRootAvailable() {
        String out = exec("id");
        return out != null && out.contains("uid=0");
    }

    /**
     * 同步执行 root 命令，返回标准输出（已 trim）。失败返回 null。
     * 需在后台线程调用，避免阻塞主线程。
     */
    public static String exec(String command) {
        Process process = null;
        try {
            process = new ProcessBuilder("su", "-c", command)
                    .redirectErrorStream(true)
                    .start();
            StringBuilder out = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    out.append(line).append('\n');
                }
            }
            process.waitFor();
            return out.toString().trim();
        } catch (Exception e) {
            return null;
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }
}
