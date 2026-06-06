import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

/**
 * Windows 数字许可证激活工具 - Swing UI 版（修复中文乱码）
 */
public class Main extends JFrame {
    // 脚本路径数组
    private static final String[] PS1_PATHS = {
            ".\\HWID.ps1",
    };
    // 统一编码 GBK
    private static final Charset GBK = Charset.forName("GBK");
    private static final Font CHINESE_FONT = new Font("微软雅黑", Font.PLAIN, 12);

    // UI 组件
    private JTextArea txtLog;
    private JButton btnStart;
    private JLabel lblSystemInfo;

    // 系统版本枚举
    public enum WinVersion {
        WIN7, WIN8, WIN10, WIN11, UNKNOWN
    }

    public Main() {
        // 窗口基础配置
        setTitle("Digital Entitlement Activation (HWID) 激活工具");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 顶部系统信息栏
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        lblSystemInfo = new JLabel("系统检测中...");
        lblSystemInfo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        topPanel.add(lblSystemInfo);
        add(topPanel, BorderLayout.NORTH);

        // 中间日志区域：强制中文字体，解决问号乱码
        txtLog = new JTextArea();
        txtLog.setFont(CHINESE_FONT);
        txtLog.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(txtLog);
        add(scrollPane, BorderLayout.CENTER);

        // 底部按钮区域
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnStart = new JButton("开始执行激活流程");
        btnStart.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        btnStart.setPreferredSize(new Dimension(180, 40));
        bottomPanel.add(btnStart);
        add(bottomPanel, BorderLayout.SOUTH);

        // 初始化系统信息
        initSystemInfo();

        // 按钮点击事件
        btnStart.addActionListener(e -> startActivateTask());
    }

    /**
     * 初始化系统版本、位数信息
     */
    private void initSystemInfo() {
        WinVersion version = getWindowsVersion();
        String verText = getVersionDesc(version);
        String bitText = isSystem64Bit() ? "64位" : "32位";
        lblSystemInfo.setText("当前系统：" + verText + " | 系统位数：" + bitText);

        // 限制仅 Win10/Win11 运行
        if (version != WinVersion.WIN10 && version != WinVersion.WIN11) {
            appendLog("【错误】本工具仅支持 Windows 10 / Windows 11，程序即将退出！");
            btnStart.setEnabled(false);
        }
    }

    /**
     * 开始激活任务（子线程防止UI卡死）
     */
    private void startActivateTask() {
        btnStart.setEnabled(false);
        appendLog("========================================");
        appendLog("请确认已关闭杀毒软件，开始检测管理员权限...");

        new Thread(() -> {
            // 1. 检测管理员权限
            if (!isAdmin()) {
                appendLog("【提示】当前非管理员权限，正在以管理员身份重启程序...");
                try {
                    restartAsAdmin();
                } catch (Exception ex) {
                    appendLog("【错误】提权重启失败：" + ex.getMessage());
                }
                SwingUtilities.invokeLater(this::dispose);
                return;
            }
            appendLog("【成功】已获取管理员权限");

            // 2. 修改 PowerShell 执行策略
            appendLog("正在配置 PowerShell 执行策略...");
            setPowerShellPolicy();
            appendLog("【成功】PowerShell 策略配置完成");

            // 3. 逐个执行 PS1 脚本
            for (String path : PS1_PATHS) {
                appendLog("\n---------- 开始执行脚本：" + path + " ----------");
                try {
                    ProcessBuilder pb = new ProcessBuilder("powershell.exe", "-File", path);
                    pb.directory(new File("."));
                    Process process = pb.start();

                    // 标准输出 GBK 读取
                    BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream(), GBK));
                    String line;
                    while ((line = in.readLine()) != null) {
                        appendLog(line);
                    }
                    // 错误输出 GBK 读取
                    BufferedReader err = new BufferedReader(new InputStreamReader(process.getErrorStream(), GBK));
                    while ((line = err.readLine()) != null) {
                        appendLog("[错误] " + line);
                    }

                    int code = process.waitFor();
                    appendLog("脚本 " + path + " 执行完毕，退出码：" + code);
                    in.close();
                    err.close();
                } catch (Exception ex) {
                    appendLog("【异常】执行脚本 " + path + " 失败：" + ex.getMessage());
                }
            }

            appendLog("\n========================================");
            appendLog("所有脚本执行完成！");
            appendLog("请重启电脑完成激活。若提示 Fail，请检查是否为完整管理员权限。");
            appendLog("========================================");

            SwingUtilities.invokeLater(() -> btnStart.setEnabled(true));
        }).start();
    }

    /**
     * 日志追加（UI线程安全）
     */
    private void appendLog(String msg) {
        SwingUtilities.invokeLater(() -> txtLog.append(msg + "\r\n"));
    }

    // ==================== 工具方法 ====================
    private static boolean isAdmin() {
        try {
            Process process = new ProcessBuilder("cmd.exe", "/c", "net session")
                    .redirectErrorStream(true)
                    .start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void restartAsAdmin() throws Exception {
        String javaPath = System.getProperty("java.home") + "\\bin\\javaw.exe";
        String jarPath = Main.class.getProtectionDomain()
                .getCodeSource().getLocation().getPath();
        jarPath = jarPath.replace("/", "\\").substring(1);

        String[] cmd = {
                "powershell",
                "Start-Process",
                "\"" + javaPath + "\"",
                "-ArgumentList",
                "\"-jar\",\"" + jarPath + "\"",
                "-Verb", "RunAs"
        };
        new ProcessBuilder(cmd).start();
    }

    private void setPowerShellPolicy() {
        try {
            String[] psCmd = {
                    "powershell",
                    "-Command",
                    "Set-ExecutionPolicy RemoteSigned -Scope LocalMachine -Force"
            };
            Process process = new ProcessBuilder(psCmd)
                    .redirectErrorStream(true)
                    .start();
            // 改用 GBK 读取，防止乱码
            BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream(), GBK));
            String line;
            while ((line = br.readLine()) != null) {
                appendLog(line);
            }
            br.close();
            process.waitFor();
        } catch (Exception e) {
            appendLog("【警告】修改PowerShell策略失败：" + e.getMessage());
        }
    }

    public static WinVersion getWindowsVersion() {
        String os = System.getProperty("os.name").toLowerCase();
        if (!os.contains("win")) {
            return WinVersion.UNKNOWN;
        }

        String versionStr = "";
        try {
            Process pb = new ProcessBuilder("cmd.exe", "/c", "ver")
                    .redirectErrorStream(true)
                    .start();
            // 系统命令强制 GBK 读取
            BufferedReader br = new BufferedReader(new InputStreamReader(pb.getInputStream(), GBK));
            String line;
            while ((line = br.readLine()) != null) {
                versionStr += line;
            }
            br.close();
            pb.waitFor();
        } catch (Exception e) {
            return WinVersion.UNKNOWN;
        }

        if (versionStr.contains("6.1")) {
            return WinVersion.WIN7;
        } else if (versionStr.contains("6.2") || versionStr.contains("6.3")) {
            return WinVersion.WIN8;
        } else if (versionStr.contains("10.0")) {
            try {
                Process buildPb = new ProcessBuilder("cmd.exe", "/c", "wmic os get BuildNumber /value")
                        .redirectErrorStream(true)
                        .start();
                BufferedReader buildBr = new BufferedReader(new InputStreamReader(buildPb.getInputStream(), GBK));
                String buildLine;
                int buildNum = 0;
                while ((buildLine = buildBr.readLine()) != null) {
                    if (buildLine.startsWith("BuildNumber=")) {
                        buildNum = Integer.parseInt(buildLine.replace("BuildNumber=", "").trim());
                        break;
                    }
                }
                buildBr.close();
                buildPb.waitFor();
                return buildNum >= 22000 ? WinVersion.WIN11 : WinVersion.WIN10;
            } catch (Exception e) {
                return WinVersion.WIN10;
            }
        }
        return WinVersion.UNKNOWN;
    }

    public static boolean isSystem64Bit() {
        String arch = System.getProperty("os.arch");
        return "amd64".equals(arch) || "x86_64".equals(arch);
    }

    private static String getVersionDesc(WinVersion version) {
        switch (version) {
            case WIN7: return "Windows 7";
            case WIN8: return "Windows 8 / 8.1";
            case WIN10: return "Windows 10";
            case WIN11: return "Windows 11";
            default: return "未知系统 / 非Windows";
        }
    }

    public static void main(String[] args) {
        // 全局设置Swing默认字体（兜底方案）
        UIManager.put("TextArea.font", new Font("微软雅黑", Font.PLAIN, 12));
        UIManager.put("Label.font", new Font("微软雅黑", Font.PLAIN, 12));
        UIManager.put("Button.font", new Font("微软雅黑", Font.PLAIN, 12));

        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}