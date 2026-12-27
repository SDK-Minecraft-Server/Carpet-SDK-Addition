package com.renzaifei.carpetsdkaddition.api.recipe;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.Validator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class RecipeRuleObserver extends Validator<Boolean> {

    @Override
    public Boolean validate(@Nullable CommandSourceStack commandSourceStack, CarpetRule<Boolean> carpetRule, Boolean aBoolean, String s) {
        if (commandSourceStack != null && !Objects.equals(carpetRule.value(), aBoolean)) {
            MinecraftServer server = commandSourceStack.getServer();
            // Startup settings are applied together in onServerLoadedWorlds.
            if (server.getLevel(Level.OVERWORLD) != null) {
                RecipeRuleHelper.onValueChange(server);
            }
        }
        return aBoolean;
    }
}
