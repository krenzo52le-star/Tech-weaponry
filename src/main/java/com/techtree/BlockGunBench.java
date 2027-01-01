package com.techtree;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockGunBench extends Block {
    public BlockGunBench() {
        super(Material.WOOD);
        setRegistryName(TechTree.ID, "gun_bench");
        setTranslationKey(TechTree.ID + ".gun_bench");
        setHardness(2.5F);
        setSoundType(SoundType.WOOD);
        setHarvestLevel("axe", 0);
        setCreativeTab(TechTree.TAB);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (!world.isRemote) {
            player.openGui(TechTree.instance, 0, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}
