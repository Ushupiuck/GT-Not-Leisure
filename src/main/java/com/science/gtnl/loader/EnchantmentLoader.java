package com.science.gtnl.loader;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;

import com.science.gtnl.common.enchantment.MajoBroomEnchantment;
import com.science.gtnl.common.enchantment.MajoBroomEnchantment.Skill;
import com.science.gtnl.config.ItemConfig;

public class EnchantmentLoader {

    public static Enchantment landSkills;
    public static Enchantment airSkills;
    public static Enchantment hovering;
    public static Enchantment seabreeze;

    public static void registry() {
        if (landSkills != null) return;
        ItemConfig.Broom config = ItemConfig.broom;
        int[] ids = { config.landSkillsEnchantmentId, config.airSkillsEnchantmentId, config.hoveringEnchantmentId,
            config.seabreezeEnchantmentId };
        String[] keys = { "landSkillsEnchantmentId", "airSkillsEnchantmentId", "hoveringEnchantmentId",
            "seabreezeEnchantmentId" };
        Set<Integer> assigned = new HashSet<>();
        StringBuilder conflicts = new StringBuilder();
        for (int i = 0; i < ids.length; i++) {
            int id = ids[i];
            String reason = null;
            if (id < 0 || id >= Enchantment.enchantmentsList.length) {
                reason = "outside registry range 0-" + (Enchantment.enchantmentsList.length - 1);
            } else if (!assigned.add(id)) {
                reason = "duplicate configured broom ID";
            } else {
                Enchantment existing = Enchantment.enchantmentsList[id];
                if (existing != null) {
                    reason = "occupied by " + existing.getClass().getName() + " (" + existing.getName() + ")";
                }
            }
            if (reason != null) {
                conflicts.append("\n  ").append(keys[i]).append('=').append(id).append(": ").append(reason);
            }
        }
        if (conflicts.length() != 0) {
            throw new IllegalStateException(
                "GTNL broom enchantment ID conflicts:" + conflicts
                    + "\nSet four unique unused IDs in config/GTNotLeisure/item.cfg, item.broom."
                    + "\n" + suggestFreeIds()
                    + "\nClient and server IDs must match. Do not change IDs used by enchanted items in an existing save"
                    + " without migrating the affected item NBT.");
        }
        landSkills = register(config.landSkillsEnchantmentId, Skill.LAND_SKILLS);
        airSkills = register(config.airSkillsEnchantmentId, Skill.AIR_SKILLS);
        hovering = register(config.hoveringEnchantmentId, Skill.HOVERING);
        seabreeze = register(config.seabreezeEnchantmentId, Skill.SEABREEZE);
    }

    // Diagnostic only: never assign or persist IDs based on mod load order.
    private static String suggestFreeIds() {
        Enchantment[] registry = Enchantment.enchantmentsList;
        // Search the expanded registry first, then the vanilla range for installations without EndlessIDs.
        int start = registry.length >= 2304 ? 2300 : 0;
        for (int offset = 0; offset < registry.length; offset++) {
            int first = (start + offset) % registry.length;
            if (first > registry.length - 4) continue;
            if (registry[first] == null && registry[first + 1] == null
                && registry[first + 2] == null && registry[first + 3] == null) {
                return "Four consecutive IDs currently free (verify against later-loading mods): "
                    + first + ", " + (first + 1) + ", " + (first + 2) + ", " + (first + 3);
            }
        }
        return "No consecutive block of four free IDs found; inspect the registry for four separate free IDs.";
    }

    private static Enchantment register(int id, Skill skill) {
        Enchantment enchantment = new MajoBroomEnchantment(id, skill);
        Enchantment.addToBookList(enchantment);
        return enchantment;
    }

    public static int getLevel(Enchantment enchantment, ItemStack stack) {
        if (enchantment == null || stack == null) return 0;
        return Math.max(
            0,
            Math.min(enchantment.getMaxLevel(), EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack)));
    }

    public static int getFlightDurationTicks(ItemStack stack) {
        int level = getLevel(hovering, stack);
        return ItemConfig.broom.flightDurationSeconds * 20 * (4 + level) / 4;
    }
}
