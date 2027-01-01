package com.techtree;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;

public class BlockSulfurOre extends Block {
    public BlockSulfurOre() {
        super(Material.ROCK);
        setRegistryName(TechTree.ID, "sulfur_ore");
        setUnlocalizedName(TechTree.ID + ".sulfur_ore");
        setHardness(3.0F);
        setResistance(5.0F);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(TechTree.TAB);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return TechTree.SULFUR;
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) {
        return 2 + random.nextInt(3) + (fortune > 0 ? random.nextInt(fortune + 1) : 0);
    }

    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        Random rand = world instanceof net.minecraft.world.World ? ((net.minecraft.world.World) world).rand : new Random();
        return MathHelper.getInt(rand, 0, 2);
    }
}
