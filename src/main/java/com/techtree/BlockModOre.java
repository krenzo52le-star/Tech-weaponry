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
import net.minecraft.world.World;

/** An ore that drops a dust, or itself when there is no dust (it is smelted then). */
public class BlockModOre extends Block {
    private final Item drop;

    public BlockModOre(String name, Item drop) {
        super(Material.ROCK);
        this.drop = drop;
        setRegistryName(TechTree.ID, name);
        setTranslationKey(TechTree.ID + "." + name);
        setHardness(3.0F);
        setResistance(5.0F);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(TechTree.TAB);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return drop != null ? drop : Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) {
        if (drop == null) return 1;
        return 2 + random.nextInt(3) + (fortune > 0 ? random.nextInt(fortune + 1) : 0);
    }

    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        if (drop == null) return 0;
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        return MathHelper.getInt(rand, 0, 2);
    }
}
