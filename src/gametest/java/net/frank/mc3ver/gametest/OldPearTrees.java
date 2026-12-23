package net.frank.mc3ver.gametest;

import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.frank.mc3ver.Mc3verMod;
import net.frank.mc3ver.grove.GroveShapeLogic;
import net.frank.mc3ver.grove.OldPearTreeLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Findet alte Birnbäume, ohne ihre Chunks zu erzeugen. */
final class OldPearTrees {

    private static final ResourceKey<Structure> HEART =
            ResourceKey.create(Registries.STRUCTURE, Mc3verMod.id("pear_grove_heart"));
    private static final int SEARCH_RADIUS_CHUNKS = 64;

    /** Stammfuß und Bauplan-Seed eines alten Birnbaums. */
    record OldTree(BlockPos pos, long layoutSeed) {}

    private OldPearTrees() {}

    static Optional<OldTree> nearest(ServerLevel level, int x, int z) {
        Holder<Structure> heart =
                level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(HEART);
        Pair<BlockPos, Holder<Structure>> found = level.getChunkSource()
                .getGenerator()
                .findNearestMapStructure(
                        level, HolderSet.direct(heart), new BlockPos(x, 0, z), SEARCH_RADIUS_CHUNKS, false);
        if (found == null) return Optional.empty();
        int gx = GroveShapeLogic.gridOf(found.getFirst().getX() + 8);
        int gz = GroveShapeLogic.gridOf(found.getFirst().getZ() + 8);
        GroveShapeLogic.Heart h = GroveShapeLogic.heart(level.getSeed(), gx, gz);
        BlockPos pos = new BlockPos(h.treeX(), generatorGround(level, h.treeX(), h.treeZ()), h.treeZ());
        return Optional.of(new OldTree(pos, OldPearTreeLogic.layoutSeed(level.getSeed(), gx, gz)));
    }

    static int generatorGround(ServerLevel level, int x, int z) {
        return level.getChunkSource()
                .getGenerator()
                .getBaseHeight(
                        x,
                        z,
                        Heightmap.Types.WORLD_SURFACE_WG,
                        level,
                        level.getChunkSource().randomState());
    }
}
