package com.techtree;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** Right click: fire if loaded, otherwise reload. The state lives in NBT so the client can animate it. */
public class ItemMusket extends Item {
    public static final int NONE = 0, RELOAD = 1, FIRE = 2;
    private int shotTick = 3; // a flintlock needs a moment to light the charge
    private boolean percussion;
    private double range = 80, aimedSpread = -1;
    private boolean rifle;

    private final float damage;
    private final double spread;
    private final int reloadTicks, fireTicks;
    /** Ticks of: half cock, bite, powder in pan, charge, ramrod twice, full cock. */
    private final int[] sounds;

    public ItemMusket(float damage, double spread, int reloadTicks, int fireTicks, int[] sounds) {
        this.damage = damage;
        this.spread = spread;
        this.reloadTicks = reloadTicks;
        this.fireTicks = fireTicks;
        this.sounds = sounds;
    }

    /** A rifle takes rifle cartridges, reaches further and is very accurate while aiming (sneaking). */
    public ItemMusket asRifle(double range, double aimedSpread) {
        this.rifle = true;
        this.range = range;
        this.aimedSpread = aimedSpread;
        return this;
    }

    /** Percussion lock: fires almost at once and takes Minie cartridges. */
    public ItemMusket asPercussion() {
        this.percussion = true;
        this.shotTick = 1;
        return this;
    }

    private Item ammo() {
        if (percussion) return TechTree.MINIE_CARTRIDGE;
        return rifle ? TechTree.RIFLE_CARTRIDGE : TechTree.CARTRIDGE;
    }

    public static NBTTagCompound tag(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        return stack.getTagCompound();
    }

    private static void start(NBTTagCompound tag, int action, World world) {
        tag.setByte("action", (byte) action);
        tag.setLong("start", world.getTotalWorldTime());
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (hand == EnumHand.MAIN_HAND && !world.isRemote) {
            NBTTagCompound tag = tag(stack);
            if (tag.getByte("action") == NONE) {
                if (tag.getBoolean("loaded")) {
                    start(tag, FIRE, world);
                } else if (player.capabilities.isCreativeMode || findCartridge(player) >= 0) {
                    start(tag, RELOAD, world);
                } else {
                    player.sendStatusMessage(new TextComponentTranslation(percussion ? "msg.techtree.no_minie_ammo"
                        : rifle ? "msg.techtree.no_rifle_ammo" : "msg.techtree.no_ammo"), true);
                }
            }
        }
        // FAIL: no vanilla "item used" dip and nothing happens with the off hand
        return new ActionResult<>(EnumActionResult.FAIL, stack);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isRemote || !(entity instanceof EntityPlayer) || !stack.hasTagCompound()) return;
        EntityPlayer player = (EntityPlayer) entity;
        NBTTagCompound tag = stack.getTagCompound();
        int action = tag.getByte("action");
        if (action == NONE) return;
        long t = world.getTotalWorldTime() - tag.getLong("start");
        if (player.getHeldItemMainhand() != stack) {
            // putting the musket away interrupts the reload
            tag.setByte("action", (byte) NONE);
            return;
        }
        if (action == RELOAD) {
            if (t == sounds[0]) sound(player, SoundEvents.BLOCK_LEVER_CLICK, 0.6F, 1.4F);
            if (t == sounds[1]) sound(player, SoundEvents.BLOCK_CLOTH_BREAK, 0.6F, 1.6F);
            if (t == sounds[2] || t == sounds[3]) sound(player, SoundEvents.BLOCK_SAND_PLACE, 0.5F, 1.5F);
            if (t == sounds[4] || t == sounds[5]) sound(player, SoundEvents.BLOCK_METAL_HIT, 0.7F, 1.2F);
            if (t == sounds[6]) sound(player, SoundEvents.BLOCK_LEVER_CLICK, 0.8F, 0.8F);
            if (t >= reloadTicks) {
                tag.setBoolean("loaded", takeCartridge(player));
                tag.setByte("action", (byte) NONE);
            }
        } else {
            if (t == 1) sound(player, SoundEvents.ITEM_FLINTANDSTEEL_USE, 1F, 0.8F);
            if (t == shotTick && tag.getBoolean("loaded")) {
                shoot((WorldServer) world, player);
                tag.setBoolean("loaded", false);
            }
            if (t >= fireTicks) tag.setByte("action", (byte) NONE);
        }
    }

    private int findCartridge(EntityPlayer player) {
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            if (player.inventory.getStackInSlot(i).getItem() == ammo()) return i;
        }
        return -1;
    }

    /** The cartridge is spent when the reload is finished; creative mode needs none. */
    private boolean takeCartridge(EntityPlayer player) {
        if (player.capabilities.isCreativeMode) return true;
        int slot = findCartridge(player);
        if (slot < 0) return false;
        player.inventory.decrStackSize(slot, 1);
        return true;
    }

    private static void sound(EntityPlayer p, SoundEvent s, float volume, float pitch) {
        p.world.playSound(null, p.posX, p.posY, p.posZ, s, SoundCategory.PLAYERS, volume, pitch);
    }

    private void shoot(WorldServer world, EntityPlayer player) {
        Vec3d eye = player.getPositionEyes(1F);
        // random spread, much smaller for a rifle aimed from the sneaking position
        double cone = aimedSpread >= 0 && player.isSneaking() ? aimedSpread : spread;
        Vec3d dir = player.getLookVec().add(world.rand.nextGaussian() * cone,
                world.rand.nextGaussian() * cone, world.rand.nextGaussian() * cone).normalize();
        Vec3d end = eye.add(dir.scale(range));
        RayTraceResult block = world.rayTraceBlocks(eye, end, false, true, false);
        if (block != null) end = block.hitVec;

        Entity target = null;
        Vec3d hit = end;
        double best = eye.distanceTo(end);
        AxisAlignedBB area = new AxisAlignedBB(eye.x, eye.y, eye.z, end.x, end.y, end.z).grow(1);
        List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(player, area);
        for (Entity e : list) {
            if (!(e instanceof EntityLivingBase) || !e.canBeCollidedWith()) continue;
            RayTraceResult r = e.getEntityBoundingBox().grow(0.1).calculateIntercept(eye, end);
            if (r != null && eye.distanceTo(r.hitVec) < best) {
                best = eye.distanceTo(r.hitVec);
                target = e;
                hit = r.hitVec;
            }
        }
        if (target != null && target.attackEntityFrom(DamageSource.causePlayerDamage(player), damage)
                && target instanceof IMob) {
            // hitting a monster gives points, killing it gives more
            Research.add(player, ((EntityLivingBase) target).getHealth() <= 0 ? 8 : 3);
        }
        if (target != null || block != null) {
            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, hit.x, hit.y, hit.z, 8, 0.05, 0.05, 0.05, 0.02);
        }

        Vec3d muzzle = eye.add(player.getLookVec().scale(1.6)).add(0, -0.15, 0);
        world.spawnParticle(EnumParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 6, 0.03, 0.03, 0.03, 0.02);
        world.spawnParticle(EnumParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z, 30, 0.12, 0.1, 0.12, 0.04);
        sound(player, SoundEvents.ENTITY_GENERIC_EXPLODE, 1.5F, 1.7F);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}
