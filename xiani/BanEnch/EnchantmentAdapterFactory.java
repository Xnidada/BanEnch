package xiani.BanEnch;

import xiani.BanEnch.v1_7.LegacyEnchantmentAdapter;
import xiani.BanEnch.v1_16.ModernEnchantmentAdapter;

/**
 * 附魔适配器工厂类
 * 根据服务器版本创建相应的适配器实例
 */
public class EnchantmentAdapterFactory {
    
    private static EnchantmentAdapter instance;
    
    /**
     * 获取适配器实例
     * @return 适配器实例
     */
    public static EnchantmentAdapter getAdapter() {
        if (instance == null) {
            instance = createAdapter();
        }
        return instance;
    }
    
    /**
     * 创建适配器实例
     * @return 适配器实例
     */
    private static EnchantmentAdapter createAdapter() {
        if (VersionUtils.isModern()) {
            return new ModernEnchantmentAdapter();
        } else {
            return new LegacyEnchantmentAdapter();
        }
    }
    
    /**
     * 获取配置文件名
     * @return 配置文件名
     */
    public static String getConfigFileName() {
        if (VersionUtils.isModern()) {
            return "config_modern.yml";
        } else {
            return "config.yml";
        }
    }
}