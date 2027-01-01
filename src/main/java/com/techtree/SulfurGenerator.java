package com.techtree;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

public class SulfurGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.provider.getDimension() != 0) return;
        WorldGenMinable vein = new WorldGenMinable(TechTree.SULFUR_ORE.getDefaultState(), 7);
        for (int i = 0; i < 10; i++) {
            BlockPos pos = new BlockPos(chunkX * 16 + random.nextInt(16),
                    5 + random.nextInt(55), chunkZ * 16 + random.nextInt(16));
            vein.generate(world, random, pos);
        }
    }
}
