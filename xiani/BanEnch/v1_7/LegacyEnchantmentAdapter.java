package xiani.BanEnch.v1_7;

import xiani.BanEnch.EnchantmentAdapter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

/**
 * Legacy版本（1.7-1.12）的附魔适配器实现
 * 使用数字ID来识别附魔
 */
public class LegacyEnchantmentAdapter implements EnchantmentAdapter {
    
    @Override
    public Enchantment getEnchantment(String key) {
        try {
            int id = Integer.parseInt(key);
            return Enchantment.getById(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    @Override
    public String getEnchantmentKey(Enchantment enchantment) {
        return String.valueOf(enchantment.getId());
    }
    
    @Override
    public String getEnchantmentName(Enchantment enchantment) {
        return enchantment.getName();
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