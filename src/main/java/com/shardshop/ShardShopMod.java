package com.shardshop;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ShardShopMod implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("shardshop")
                .executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    openShop(player);
                    return 1;
                })
            );
        });
    }

    private void openShop(ServerPlayerEntity player) {
        SimpleInventory inventory = new SimpleInventory(27);

        // Ametist Kazma (11. slot)
        ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        pickaxe.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, Text.literal("§dAmetist Kazma §7(500 Shard)"));
        inventory.setStack(11, pickaxe);

        // Ametist Balta (15. slot)
        ItemStack axe = new ItemStack(Items.NETHERITE_AXE);
        axe.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, Text.literal("§dAmetist Balta §7(400 Shard)"));
        inventory.setStack(15, axe);

        player.openHandledScreen(new SimpleNamedScreenHandlerFactory((syncId, playerInventory, p) -> {
            return new GenericContainerScreenHandler(net.minecraft.screen.ScreenHandlerType.GENERIC_9X3, syncId, playerInventory, inventory, 3) {
                @Override
                public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity p) {
                    if (slotIndex == 11) {
                        buyItem(player, 500, Items.NETHERITE_PICKAXE, "§dAmetist Kazma");
                    } else if (slotIndex == 15) {
                        buyItem(player, 400, Items.NETHERITE_AXE, "§dAmetist Balta");
                    }
                }
            };
        }, Text.literal("§5§lShard Shop")));
    }

    private void buyItem(ServerPlayerEntity player, int price, net.minecraft.item.Item item, String name) {
        Scoreboard scoreboard = player.getScoreboard();
        ScoreboardObjective objective = scoreboard.getNullableObjective("shard");
        if (objective == null) {
            player.sendMessage(Text.literal("§c'shard' scoreboard hedefi bulunamadı!"), false);
            return;
        }

        ReadableScoreboardScore score = scoreboard.getScore(player, objective);
        int currentShards = (score != null) ? score.getScore() : 0;

        if (currentShards >= price) {
            scoreboard.getOrCreateScore(player, objective).setScore(currentShards - price);
            ItemStack bought = new ItemStack(item);
            bought.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, Text.literal(name));
            player.getInventory().insertStack(bought);
            player.sendMessage(Text.literal("§a" + name + " §asatın alındı! Kalan Shard: §d" + (currentShards - price)), false);
        } else {
            player.sendMessage(Text.literal("§cYetersiz Shard! Gereken: " + price + " (Sende: " + currentShards + ")"), false);
        }
    }
}
