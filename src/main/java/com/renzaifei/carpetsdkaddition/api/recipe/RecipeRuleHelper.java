package com.renzaifei.carpetsdkaddition.api.recipe;

import com.renzaifei.carpetsdkaddition.CarpetSDKAddition;
import com.renzaifei.carpetsdkaddition.CarpetSDKAdditionSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.lang.reflect.Field;
import java.util.List;

public class RecipeRuleHelper {

    private RecipeRuleHelper() {}

    public static void onServerLoadedWorlds(MinecraftServer server) {
        // The first data pack load precedes carpet.conf. Restore enabled recipes
        // before Minecraft validates the first player's saved recipe book.
        if (hasActiveRecipeRule()) {
            reloadRecipes(server);
        }
    }

    public static void onValueChange(MinecraftServer server) {
        if (server == null || !server.isRunning()) {
            CarpetSDKAddition.LOGGER.warn("server is null or not running, skipping reload");
            return;
        }
        // Carpet calls validators before committing the rule. execute() may run inline.
        TickTask reload = new TickTask(server.getTickCount(), () -> reloadRecipes(server));
        //#if MC<12102
        server.tell(reload);
        //#else
        //$$ server.schedule(reload);
        //#endif
    }

    private static void reloadRecipes(MinecraftServer server) {
        if (!server.isRunning()) {
            return;
        }
        server.reloadResources(server.getPackRepository().getSelectedIds())
                .thenRunAsync(() -> {
                    List<RecipeHolder<?>> recipes = customRecipes(server);
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        awardMissingRecipes(player, recipes);
                    }
                }, server)
                .exceptionally(error -> {
                    CarpetSDKAddition.LOGGER.error("Failed to reload or unlock custom recipes", error);
                    return null;
                });
    }

    public static void onPlayerLoggedId(MinecraftServer server, ServerPlayer player) {
        if (server != null && server.isRunning() && hasActiveRecipeRule()) {
            awardMissingRecipes(player, customRecipes(server));
        }
    }

    private static List<RecipeHolder<?>> customRecipes(MinecraftServer server) {
        return server.getRecipeManager().getRecipes().stream()
                //#if MC<12102
                .filter(recipe -> recipe.id().getNamespace().equals(CarpetSDKAddition.MOD_ID))
                //#elseif MC<260100
                //$$ .filter(recipe -> recipe.id().location().getNamespace().equals(CarpetSDKAddition.MOD_ID))
                //#else
                //$$ .filter(recipe -> recipe.id().identifier().getNamespace().equals(CarpetSDKAddition.MOD_ID))
                //#endif
                .toList();
    }

    private static void awardMissingRecipes(ServerPlayer player, List<RecipeHolder<?>> recipes) {
        List<RecipeHolder<?>> missing = recipes.stream()
                .filter(recipe -> !player.getRecipeBook().contains(recipe.id()))
                .toList();
        if (!missing.isEmpty()) {
            player.awardRecipes(missing);
        }
    }

    private static boolean hasActiveRecipeRule() {
        Field[] fields = CarpetSDKAdditionSettings.class.getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(RecipeRule.class)) {
                try {
                    field.setAccessible(true);
                    if (field.getBoolean(null)) {
                        return true;
                    }
                } catch (IllegalAccessException e) {
                    CarpetSDKAddition.LOGGER.warn("Failed to access RecipeRule field: {}", field.getName(), e);
                }
            }
        }
        return false;
    }
}
