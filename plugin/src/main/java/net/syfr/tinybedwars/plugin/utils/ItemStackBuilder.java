package net.syfr.tinybedwars.plugin.utils;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.material.MaterialData;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ItemStackBuilder {

    ItemStack itemStack;
    @Getter ItemMeta itemMeta;

    public ItemStackBuilder(Material material) {
        this.itemStack = new ItemStack(material);
        this.itemMeta = this.itemStack.getItemMeta();
    }

    public ItemStackBuilder(ItemStack itemStack) {
        this.itemStack = itemStack.clone();
        this.itemMeta = this.itemStack.getItemMeta();
    }

    public ItemStackBuilder amount(int amount) {
        this.itemStack.setAmount(amount);
        return this;
    }

    public ItemStackBuilder data(byte data) {
        this.itemStack.setData(new MaterialData(this.itemStack.getType(), data));
        return this;
    }

    public ItemStackBuilder name(String name) {
        this.itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        return this;
    }

    public ItemStackBuilder lore(List<String> lore) {
        this.itemMeta.setLore(lore.stream()
                .map(k -> ChatColor.translateAlternateColorCodes('&', k))
                .collect(Collectors.toList()));
        return this;
    }

    public ItemStackBuilder addLore(List<String> lore) {
        List<String> currentLore = this.itemMeta.getLore();
        if (currentLore == null) {
            currentLore = new LinkedList<>();
        }

        currentLore.addAll(lore.stream()
                .map(k -> ChatColor.translateAlternateColorCodes('&', k))
                .collect(Collectors.toList()));
        this.itemMeta.setLore(currentLore);
        return this;
    }

    public ItemStackBuilder addEnchantment(Enchantment enchantment, int level) {
        this.itemStack.addEnchantment(enchantment, level);
        return this;
    }

    public ItemStackBuilder addEnchantment(String configurationString) {
        String[] values = configurationString.split(";");

        if (values.length != 2) {
            return this;
        }

        Enchantment enchantment = Enchantment.getByName(values[0].toUpperCase());
        int level = 1;

        try {
            level = Integer.parseInt(values[1]);
        } catch (NumberFormatException ignored) {
        }

        return this.addEnchantment(enchantment, level);
    }

    public ItemStack build() {
        this.itemStack.setItemMeta(itemMeta);
        return this.itemStack.clone();
    }

    @Override
    public ItemStackBuilder clone() {
        return new ItemStackBuilder(this.build());
    }

}
