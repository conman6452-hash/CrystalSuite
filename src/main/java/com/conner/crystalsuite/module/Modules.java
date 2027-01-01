package com.conner.crystalsuite.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.screen.slot.SlotActionType;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Modules {
    public static final Map<String, Module> ALL = new LinkedHashMap<>();
    public static int fastPlaceDelay = 1;
    public static float totemHealth = 8.0f;
    public static double crystalRange = 4.5;
    private static int fastPlaceTicks;

    private Modules() {}

    public static void load() {
        add("AutoCrystal", "Combat", "Places and attacks end crystals.", true);
        add("AutoTotem", "Combat", "Moves a totem into your offhand at low health.", true);
        add("TriggerBot", "Combat", "Attacks the living entity under your crosshair.", false);
        add("FastPlace", "Player", "Repeats block use while you hold right click.", false);
        add("AutoSprint", "Movement", "Keeps sprint enabled while moving forward.", false);
        add("Fullbright", "Render", "Client-side brightness boost (visual only).", false);
        add("AntiHunger", "Misc", "Reserved toggle for a future configurable utility.", false);
    }

    private static void add(String name, String category, String description, boolean enabled) {
        ALL.put(name, new Module(name, category, description, enabled));
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (enabled("AutoTotem")) autoTotem(mc);
        if (enabled("AutoCrystal")) autoCrystal(mc);
        if (enabled("TriggerBot")) triggerBot(mc);
        if (enabled("FastPlace")) fastPlace(mc);
        if (enabled("AutoSprint") && mc.options.forwardKey.isPressed()) mc.player.setSprinting(true);
    }

    private static boolean enabled(String name) { return ALL.get(name).enabled; }

    private static void autoTotem(MinecraftClient mc) {
        if (mc.player.getHealth() + mc.player.getAbsorptionAmount() > totemHealth) return;
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, i,
                        SlotActionType.SWAP, mc.player);
                return;
            }
        }
    }

    private static void autoCrystal(MinecraftClient mc) {
        for (EndCrystalEntity crystal : mc.world.getEntitiesByClass(EndCrystalEntity.class,
                mc.player.getBoundingBox().expand(crystalRange), Entity::isAlive)) {
            if (mc.player.squaredDistanceTo(crystal) <= crystalRange * crystalRange) {
                mc.interactionManager.attackEntity(mc.player, crystal);
                mc.player.swingHand(Hand.MAIN_HAND);
                return;
            }
        }
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var state = mc.world.getBlockState(hit.getBlockPos());
        if (!state.isOf(Blocks.OBSIDIAN) && !state.isOf(Blocks.BEDROCK)) return;
        int crystalSlot = findHotbarItem(mc, Items.END_CRYSTAL);
        if (crystalSlot < 0) return;
        int oldSlot = mc.player.getInventory().selectedSlot;
        mc.player.getInventory().selectedSlot = crystalSlot;
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.player.swingHand(Hand.MAIN_HAND);
        mc.player.getInventory().selectedSlot = oldSlot;
    }

    private static int findHotbarItem(MinecraftClient mc, net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) if (mc.player.getInventory().getStack(i).isOf(item)) return i;
        return -1;
    }

    private static void triggerBot(MinecraftClient mc) {
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity living) || target == mc.player || !living.isAlive()) return;
        if (mc.player.getAttackCooldownProgress(0.0f) >= 1.0f) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private static void fastPlace(MinecraftClient mc) {
        if (!mc.options.useKey.isPressed() || ++fastPlaceTicks < Math.max(1, fastPlaceDelay)) return;
        fastPlaceTicks = 0;
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    public static final class Module {
        public final String name, category, description;
        public boolean enabled;
        public Module(String name, String category, String description, boolean enabled) {
            this.name = name; this.category = category; this.description = description; this.enabled = enabled;
        }
    }
}
