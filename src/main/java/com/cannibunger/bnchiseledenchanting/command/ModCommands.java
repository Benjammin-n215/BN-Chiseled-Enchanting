package com.cannibunger.bnchiseledenchanting.command;

import com.cannibunger.bnchiseledenchanting.BNChiseledEnchanting;
import com.cannibunger.bnchiseledenchanting.config.BNChiseledEnchantingCommonConfig;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = BNChiseledEnchanting.MODID) // game bus by default in 1.21.1
public class ModCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    // DUPLICATE FROM EnchantingInscriberMenu.java
    // xp cost curve, minLevel + (growthMult * x^3 * ln(2.7 - discountMult * ingredients))
    public static int calculateXpCost(int enchantLevel, int filledIngredients) {
        int start = BNChiseledEnchantingCommonConfig.CONFIG.minLevel.get();
        double growth = BNChiseledEnchantingCommonConfig.CONFIG.growthMultiplier.get();
        double discount = 2.7 - BNChiseledEnchantingCommonConfig.CONFIG.discountMultiplier.get() * filledIngredients;

        return (int) Math.round(start + (growth * (enchantLevel * enchantLevel * enchantLevel) * Math.log(discount)));
    }

    // print to chat, table with values for levels vs ingredients used
    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("bnchiseledenchanting")
                .then(Commands.literal("showCost")
                .then(Commands.argument("level", IntegerArgumentType.integer(1,255))
                        .executes(context -> {
                            int maxLevel = IntegerArgumentType.getInteger(context, "level"); // int argument passed
                            int maxWidth = String.valueOf(calculateXpCost(maxLevel, 0)).length();    // dynamic width for the table

                            // set up format for table values
                            String widthFormat = "%-6s";
                            for (int i = 0; i < 5; i++) {
                                widthFormat += "| %-" + maxWidth + "d ";
                            }

                            StringBuilder output = new StringBuilder();
                            output.append(String.format(widthFormat.replace('d','s'), "Level", "0", "1", "2", "3", "4")); // header

                            // populate table
                            for (int i = 1; i <= maxLevel; i++) {
                                int a = calculateXpCost(i, 0);
                                int b = calculateXpCost(i, 1);
                                int c = calculateXpCost(i, 2);
                                int d = calculateXpCost(i, 3);
                                int e = calculateXpCost(i, 4);
                                output.append(String.format("\n"+widthFormat, i, a, b, c, d, e));
                            }
                            context.getSource().sendSuccess(() -> Component.literal(String.valueOf(output)), false); // print to chat

                            return Command.SINGLE_SUCCESS;
                        })
                ))
        );
    }
}


