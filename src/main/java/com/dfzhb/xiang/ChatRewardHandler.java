package com.dfzhb.xiang;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;

/**
 * Watches normal player chat, hands out the joke inventory reward, and calls
 * down the accompanying magic lightning strike.
 */
@EventBusSubscriber(modid = XiangMod.MOD_ID)
public final class ChatRewardHandler {
    public static final String TRIGGER = "我是萝莉控";
    public static final String REWARD_NAME = "翔";

    private ChatRewardHandler() {
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        if (!isTrigger(event.getRawText())) {
            return;
        }
        ServerPlayer player = event.getPlayer();
        giveReward(player);
        RetributionLightning.strike(player);
    }

    /**
     * Matches the complete message, allowing accidental leading/trailing
     * whitespace but not a sentence that merely contains the phrase.
     */
    public static boolean isTrigger(String rawText) {
        return rawText != null && TRIGGER.equals(rawText.strip());
    }

    /**
     * Builds the inventory reward: a cocoa bean with the custom name "翔".
     * It is intentionally NOT a Creative ME Storage Cell.
     */
    public static ItemStack createReward() {
        ItemStack reward = new ItemStack(Items.COCOA_BEANS);
        reward.set(DataComponents.CUSTOM_NAME, Component.literal(REWARD_NAME));
        return reward;
    }

    private static void giveReward(ServerPlayer player) {
        ItemStack reward = createReward();
        if (!player.getInventory().add(reward)) {
            // Inventory is full: drop it at the player's feet instead of
            // silently deleting the reward.
            player.drop(reward, false);
        }
    }
}
