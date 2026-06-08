package xiani.BanEnch.v1_16;

import xiani.BanEnch.EnchantmentAdapter;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Method;

/**
 * Modern版本（1.16-1.21）的附魔适配器实现
 * 使用NamespacedKey来识别附魔
 */
public class ModernEnchantmentAdapter implements EnchantmentAdapter {
    
    @Override
    public Enchantment getEnchantment(String key) {
        try {
            // 尝试使用getByKey方法（1.13+）
            Method getByKeyMethod = Enchantment.class.getMethod("getByKey", NamespacedKey.class);
            NamespacedKey namespacedKey = NamespacedKey.minecraft(key);
            return (Enchantment) getByKeyMethod.invoke(null, namespacedKey);
        } catch (Exception e) {
            // 如果失败，尝试使用旧版方法
            try {
                // 尝试通过名称获取附魔
                Method getByNameMethod = Enchantment.class.getMethod("getByName", String.class);
                return (Enchantment) getByNameMethod.invoke(null, key);
            } catch (Exception ex) {
                return null;
            }
        }
    }
    
    @Override
    public String getEnchantmentKey(Enchantment enchantment) {
        try {
            // 尝试使用getKey方法（1.13+）
            Method getKeyMethod = Enchantment.class.getMethod("getKey");
            NamespacedKey key = (NamespacedKey) getKeyMethod.invoke(enchantment);
            return key.getKey();
        } catch (Exception e) {
            // 如果失败，使用getName方法
            return enchantment.getName();
        }
    }
    
    @Override
    public String getEnchantmentName(Enchantment enchantment) {
        return getEnchantmentKey(enchantment);
    }
    
    @Override
    public boolean hasEnchantment(ItemStack itemStack, String key) {
        Enchantment enchantment = getEnchantment(key);
        if (enchantment == null) {
            return false;
        }
        return itemStack.containsEnchantment(enchantment);
    }
    
    @Override
    public int getEnchantmentLevel(ItemStack itemStack, String key) {
        Enchantment enchantment = getEnchantment(key);
        if (enchantment == null) {
            return 0;
        }
        return itemStack.getEnchantmentLevel(enchantment);
    }
    
    @Override
    public void setEnchantmentLevel(ItemStack itemStack, String key, int level) {
        Enchantment enchantment = getEnchantment(key);
        if (enchantment != null) {
            if (level <= 0) {
                itemStack.removeEnchantment(enchantment);
            } else {
                itemStack.addUnsafeEnchantment(enchantment, level);
            }
        }
    }
    
    @Override
    public void removeEnchantment(ItemStack itemStack, String key) {
        Enchantment enchantment = getEnchantment(key);
        if (enchantment != null) {
            itemStack.removeEnchantment(enchantment);
        }
    }
}