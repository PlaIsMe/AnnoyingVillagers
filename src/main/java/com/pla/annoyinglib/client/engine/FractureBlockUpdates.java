package com.pla.annoyinglib.client.engine;

import com.pla.annoyinglib.AnnoyingLib;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Applies temporary client blocks and coalesces chunk mesh invalidation across a tick. */
@Mod.EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class FractureBlockUpdates {
    private static final LongOpenHashSet DIRTY_SECTIONS = new LongOpenHashSet();
    private static ClientLevel pendingLevel;

    private FractureBlockUpdates() {}

    public static boolean replace(ClientLevel level, BlockPos pos, BlockState replacement) {
        if (level.isOutsideBuildHeight(pos)) return false;
        var chunk = level.getChunkSource().getChunk(SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false);
        // The chunk still owns block entities, heightmaps and light changes. Only
        // visual invalidation is deferred, avoiding two renderer updates per cell.
        if (chunk == null || chunk.setBlockState(pos, replacement, false) == null) return false;
        if (pendingLevel != level) {
            DIRTY_SECTIONS.clear();
            pendingLevel = level;
        }
        int minX = SectionPos.blockToSectionCoord(pos.getX() - 1);
        int maxX = SectionPos.blockToSectionCoord(pos.getX() + 1);
        int minY = SectionPos.blockToSectionCoord(pos.getY() - 1);
        int maxY = SectionPos.blockToSectionCoord(pos.getY() + 1);
        int minZ = SectionPos.blockToSectionCoord(pos.getZ() - 1);
        int maxZ = SectionPos.blockToSectionCoord(pos.getZ() + 1);
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) DIRTY_SECTIONS.add(SectionPos.asLong(x, y, z));
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void flush(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pendingLevel == null) return;
        var minecraft = Minecraft.getInstance();
        if (pendingLevel == minecraft.level) {
            var sections = DIRTY_SECTIONS.iterator();
            while (sections.hasNext()) {
                long section = sections.nextLong();
                minecraft.levelRenderer.setSectionDirty(SectionPos.x(section), SectionPos.y(section), SectionPos.z(section));
            }
        }
        DIRTY_SECTIONS.clear();
        pendingLevel = null;
    }
}
