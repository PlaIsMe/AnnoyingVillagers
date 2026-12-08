package com.pla.annoyinglib.util;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.annoyinglib.network.ClientboundProgression;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraftforge.network.PacketDistributor;

public final class ProgressionUtil {
    private ProgressionUtil() {
    }

    public static boolean isDifficulty(Difficulty difficulty) {
        MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        return server != null && isDifficulty(server, difficulty);
    }

    public static boolean isDifficulty(MinecraftServer server, Difficulty difficulty) {
        return getDifficulty(server) == difficulty;
    }

    public static boolean isAtLeastDifficulty(Difficulty difficulty) {
        MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        return server != null && isAtLeastDifficulty(server, difficulty);
    }

    public static boolean isAtLeastDifficulty(MinecraftServer server, Difficulty difficulty) {
        return getDifficulty(server).ordinal() >= difficulty.ordinal();
    }

    public static Difficulty getDifficulty(MinecraftServer server) {
        return ProgressionData.get(server).getDifficulty();
    }

    public static boolean setDifficulty(MinecraftServer server, Difficulty difficulty) {
        ProgressionData data = ProgressionData.get(server);
        Difficulty previous = data.getDifficulty();
        boolean changed = data.setDifficulty(difficulty);
        if (previous != difficulty) broadcastDifficulty(server, difficulty);
        return changed;
    }

    public static void increaseDifficulty(MinecraftServer server, Difficulty difficulty) {
        if (ProgressionData.get(server).increaseDifficulty(difficulty)) {
            broadcastDifficulty(server, difficulty);
        }
    }

    public static void sendDifficulty(ServerPlayer player) {
        AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player),
                new ClientboundProgression(getDifficulty(player.server)));
    }

    private static void broadcastDifficulty(MinecraftServer server, Difficulty difficulty) {
        ClientboundProgression message = new ClientboundProgression(difficulty);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    private static void increaseHistoricalDifficulty(MinecraftServer server, Difficulty difficulty) {
        if (!ProgressionData.get(server).isManualDifficulty()) {
            increaseDifficulty(server, difficulty);
        }
    }

    public static void reconcileHistoricalProgression(MinecraftServer server) {
        reconcileDragonFightProgression(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            reconcileHistoricalProgression(player);
        }
    }

    public static void reconcileDragonFightProgression(MinecraftServer server) {
        if (isAtLeastDifficulty(server, Difficulty.HARD)) {
            return;
        }

        ServerLevel end = server.getLevel(Level.END);
        if (end != null) {
            EndDragonFight dragonFight = end.getDragonFight();
            if (dragonFight != null && dragonFight.hasPreviouslyKilledDragon()) {
                increaseHistoricalDifficulty(server, Difficulty.HARD);
            }
        }
    }

    public static void reconcileHistoricalProgression(ServerPlayer player) {
        MinecraftServer server = player.server;
        if (player.level().dimension().equals(Level.END)
                || hasAdvancement(player, "minecraft:end/root")
                || hasAdvancement(player, "minecraft:story/enter_the_end")
                || hasAdvancement(player, "minecraft:end/kill_dragon")) {
            increaseHistoricalDifficulty(server, Difficulty.HARD);
        } else if (player.level().dimension() != Level.OVERWORLD
                || hasAdvancement(player, "minecraft:story/enter_the_nether")) {
            increaseHistoricalDifficulty(server, Difficulty.MEDIUM);
        }
    }

    private static boolean hasAdvancement(ServerPlayer player, String id) {
        ResourceLocation resourceLocation = ResourceLocation.tryParse(id);
        if (resourceLocation == null) {
            return false;
        }

        Advancement advancement = player.server.getAdvancements().getAdvancement(resourceLocation);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }
}
