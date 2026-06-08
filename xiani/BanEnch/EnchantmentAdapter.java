package xiani.BanEnch;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

/**
 * 附魔适配器接口
 * 用于抽象不同版本的附魔操作
 */
public interface EnchantmentAdapter {
    
    /**
     * 根据配置键获取附魔对象
     * @param key 配置键（数字ID或字符串键）
     * @return 附魔对象，如果不存在返回null
     */
    Enchantment getEnchantment(String key);
    
    /**
     * 获取附魔的配置键
     * @param enchantment 附魔对象
     * @return 配置键（数字ID或字符串键）
     */
    String getEnchantmentKey(Enchantment enchantment);
    
    /**
     * 获取附魔名称
     * @param enchantment 附魔对象
     * @return 附魔名称
     */
    String getEnchantmentName(Enchantment enchantment);
    
    /**
     * 检查物品是否包含指定附魔
     * @param itemStack 物品
     * @param key 附魔键
     * @return true表示包含该附魔
     */
    boolean hasEnchantment(ItemStack itemStack, String key);
    
    /**
     * 获取物品上指定附魔的等级
     * @param itemStack 物品
     * @param key 附魔键
     * @return 附魔等级，如果不存在返回0
     */
    int getEnchantmentLevel(ItemStack itemStack, String key);
    
    /**
     * 设置物品的附魔等级
     * @param itemStack 物品
     * @param key 附魔键
     * @param level 等级
     */
    void setEnchantmentLevel(ItemStack itemStack, String key, int level);
    
    /**
     * 移除物品的附魔
     * @param itemStack 物品
     * @param key 附魔键
     */
    void removeEnchantment(ItemStack itemStack, String key);
}