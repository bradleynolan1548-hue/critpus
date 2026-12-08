package com.critlepus;

import net.minecraft.item.ItemStack;

import java.util.Locale;

public final class Names {
    private Names() {}

    public static boolean matches(ItemStack stack, String needle) {
        if (stack == null || stack.isEmpty() || needle == null || needle.isEmpty()) return false;
        String name = stack.getName().getString().replaceAll("\u00a7.", "").toLowerCase(Locale.ROOT);
        return name.contains(needle.toLowerCase(Locale.ROOT));
    }
}
