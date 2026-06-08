package xiani.BanEnch;

import org.bukkit.Bukkit;

/**
 * 版本检测工具类
 * 用于检测服务器的Minecraft版本，并确定使用哪个版本的实现
 */
public class VersionUtils {
    
    /**
     * 版本范围枚举
     */
    public enum VersionRange {
        LEGACY,     // 1.7-1.12版本（使用数字ID）
        MODERN      // 1.16-1.21版本（使用NamespacedKey）
    }
    
    /**
     * 获取服务器的Minecraft版本
     * @return 版本字符串，例如 "1.16.5", "1.20.1"
     */
    public static String getMinecraftVersion() {
        try {
            // 尝试使用反射调用 getMinecraftVersion() (1.12.1+)
            java.lang.reflect.Method method = Bukkit.getServer().getClass().getMethod("getMinecraftVersion");
            return (String) method.invoke(Bukkit.getServer());
        } catch (Exception e) {
            // 反射失败，使用备用方案
        }
        
        try {
            // 旧版本备用方案：从包名提取版本
            String packageName = Bukkit.getServer().getClass().getPackage().getName();
            String[] parts = packageName.split("\\.");
            if (parts.length > 3) {
                return parts[3].substring(1).replace("_", ".");
            }
        } catch (Exception ex) {
            // 忽略
        }
        
        // 最后尝试从Bukkit版本字符串解析
        String bukkitVersion = Bukkit.getBukkitVersion();
        if (bukkitVersion.contains("-")) {
            return bukkitVersion.substring(0, bukkitVersion.indexOf("-"));
        }
        return bukkitVersion;
    }
    
    /**
     * 获取主版本号（例如 1.16.5 -> 16）
     * @return 主版本号
     */
    public static int getMajorVersion() {
        String version = getMinecraftVersion();
        String[] parts = version.split("\\.");
        if (parts.length >= 2) {
            return Integer.parseInt(parts[1]);
        }
        return 0;
    }
    
    /**
     * 获取版本范围
     * @return 版本范围枚举
     */
    public static VersionRange getVersionRange() {
        int majorVersion = getMajorVersion();
        if (majorVersion >= 16) {
            return VersionRange.MODERN;
        } else {
            return VersionRange.LEGACY;
        }
    }
    
    /**
     * 检查是否为Legacy版本（1.7-1.12）
     * @return true表示是Legacy版本
     */
    public static boolean isLegacy() {
        return getVersionRange() == VersionRange.LEGACY;
    }
    
    /**
     * 检查是否为Modern版本（1.16+）
     * @return true表示是Modern版本
     */
    public static boolean isModern() {
        return getVersionRange() == VersionRange.MODERN;
    }
    
    /**
     * 获取配置文件名
     * @param baseName 基础配置文件名
     * @return 带版本后缀的配置文件名
     */
    public static String getConfigFileName(String baseName) {
        if (isModern()) {
            return baseName.replace(".yml", "_modern.yml");
        } else {
            return baseName;
        }
    }
}