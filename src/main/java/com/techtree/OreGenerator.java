package com.techtree;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

public class OreGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.provider.getDimension() != 0) return;
        // block, vein size, veins per chunk, min height, height range
        vein(TechTree.SULFUR_ORE, 7, 10, 5, 55, random, chunkX, chunkZ, world);
        vein(TechTree.SALTPETER_ORE, 8, 8, 30, 40, random, chunkX, chunkZ, world);
        vein(TechTree.LEAD_ORE, 6, 8, 5, 40, random, chunkX, chunkZ, world);
    }

    private static void vein(Block block, int size, int count, int minY, int range,
                             Random random, int chunkX, int chunkZ, World world) {
        WorldGenMinable vein = new WorldGenMinable(block.getDefaultState(), size);
        for (int i = 0; i < count; i++) {
            BlockPos pos = new BlockPos(chunkX * 16 + random.nextInt(16),
                    minY + random.nextInt(range), chunkZ * 16 + random.nextInt(16));
            vein.generate(world, random, pos);
        }
    }
}
