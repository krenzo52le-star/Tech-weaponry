package com.techtree;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** First person view of the musket: moving parts and the player's own arms. */
@Mod.EventBusSubscriber(modid = TechTree.ID, value = Side.CLIENT)
public class MusketRenderer {
    private static final String[] PARTS = {"body", "cock", "frizzen", "rod", "cart"};

    /** Everything that differs between the two guns. */
    private static final class Gun {
        final String prefix;
        final float scale, gripX, gripY, cockX, cockY, panX, panY;
        final Vec3d rightShoulder;

        Gun(String prefix, float scale, float gripX, float gripY, float cockX, float cockY,
            float panX, float panY, Vec3d rightShoulder) {
            this.prefix = prefix;
            this.scale = scale;
            this.gripX = gripX;
            this.gripY = gripY;
            this.cockX = cockX;
            this.cockY = cockY;
            this.panX = panX;
            this.panY = panY;
            this.rightShoulder = rightShoulder;
        }

        ResourceLocation part(String name) {
            return new ResourceLocation(TechTree.ID, prefix + name);
        }
    }

    private static final Gun MUSKET = new Gun("musket_", 0.68F, -6F, 7.4F, -3.05F, 8.25F, -0.2F, 8.9F,
            new Vec3d(1.25, -1.15, -0.35));
    private static final Gun PISTOL = new Gun("pistol_", 0.5F, -1.15F, 5.3F, 4.55F, 8.24F, 8.79F, 8.85F,
            new Vec3d(1.2, -0.95, -0.4));

    private static final Gun BAKER = new Gun("baker_", 0.62F, -2.54F, 8.33F, -0.1F, 9.56F, 2.23F, 9.71F,
            new Vec3d(1.25, -1.15, -0.35));
    private static final Gun MINIE = new Gun("minie_", 0.62F, -7F, 7.66F, -2.95F, 8.51F, -1.75F, 8.05F,
            new Vec3d(1.25, -1.15, -0.35));
    /** 0 = from the hip, 1 = looking down the sights; previous and current tick. */
    private static float aim, lastAim;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        lastAim = aim;
        boolean aiming = false;
        if (player != null && player.isSneaking()) {
            ItemStack stack = player.getHeldItemMainhand();
            if (stack.getItem() == TechTree.BAKER || stack.getItem() == TechTree.MINIE) {
                NBTTagCompound tag = stack.getTagCompound();
                aiming = tag == null || tag.getByte("action") != ItemMusket.RELOAD;
            }
        }
        aim = MathHelper.clamp(aim + (aiming ? 0.2F : -0.2F), 0F, 1F);
    }

    /** Zoom while aiming. */
    @SubscribeEvent
    public static void zoom(FOVUpdateEvent e) {
        if (aim > 0F && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0) {
            e.setNewfov(e.getNewfov() * (1F - 0.6F * aim));
        }
    }

    @SubscribeEvent
    public static void models(ModelRegistryEvent e) {
        variants(TechTree.MUSKET, MUSKET);
        variants(TechTree.PISTOL, PISTOL);
        variants(TechTree.BAKER, BAKER);
        variants(TechTree.MINIE, MINIE);
    }

    private static void variants(Item item, Gun gun) {
        ResourceLocation[] all = new ResourceLocation[PARTS.length + 1];
        all[0] = item.getRegistryName();
        for (int i = 0; i < PARTS.length; i++) all[i + 1] = gun.part(PARTS[i]);
        if (gun == BAKER || gun == MINIE) { // greased patch or percussion cap
            all = Arrays.copyOf(all, all.length + 1);
            all[all.length - 1] = gun.part("patch");
        }
        ModelLoader.registerItemVariants(item, all);
    }

    @SubscribeEvent
    public static void hand(RenderSpecificHandEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        AbstractClientPlayer player = mc.player;
        ItemStack stack = player.getHeldItemMainhand();
        boolean pistol = stack.getItem() == TechTree.PISTOL;
        boolean minie = stack.getItem() == TechTree.MINIE;
        boolean rifle = minie || stack.getItem() == TechTree.BAKER;
        if (!pistol && !rifle && stack.getItem() != TechTree.MUSKET) return;
        Gun gun = pistol ? PISTOL : minie ? MINIE : rifle ? BAKER : MUSKET;
        NBTTagCompound tag = stack.getTagCompound();
        int action = tag == null ? ItemMusket.NONE : tag.getByte("action");
        boolean loaded = tag != null && tag.getBoolean("loaded");
        // a musket needs both hands, a pistol leaves the off hand alone until it is busy
        if (event.getHand() == EnumHand.MAIN_HAND || !pistol || action != ItemMusket.NONE) event.setCanceled(true);
        if (event.getHand() != EnumHand.MAIN_HAND || player.isInvisible()) return;
        float[][] reload = pistol ? PistolFrames.RELOAD : minie ? MinieFrames.RELOAD : rifle ? BakerFrames.RELOAD : MusketFrames.RELOAD;
        float[][] fire = pistol ? PistolFrames.FIRE : minie ? MinieFrames.FIRE : rifle ? BakerFrames.FIRE : MusketFrames.FIRE;
        float[] f;
        if (action == ItemMusket.NONE) {
            // idle: loaded = end of the reload, empty = end of the shot
            f = MusketFrames.sample(loaded ? reload : fire, 999F);
        } else {
            float t = mc.world.getTotalWorldTime() - tag.getLong("start") + event.getPartialTicks();
            f = MusketFrames.sample(action == ItemMusket.RELOAD ? reload : fire, t);
        }

        if (rifle && action != ItemMusket.RELOAD) {
            float a = lastAim + (aim - lastAim) * event.getPartialTicks();
            f = f.clone(); // sample() may hand out the keyframe itself
            for (int i = 1; i <= 12; i++) f[i] += (minie ? MinieFrames.AIM : BakerFrames.AIM)[i] * a;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(0F, -event.getEquipProgress() * 0.6F, 0F);
        GlStateManager.enableRescaleNormal();
        GlStateManager.color(1F, 1F, 1F, 1F);

        arm(mc, player, new Vec3d(f[7], f[8], f[9]), gun.rightShoulder, true);
        // the idle pistol is held in one hand
        if (!pistol || action != ItemMusket.NONE) arm(mc, player, new Vec3d(f[10], f[11], f[12]), new Vec3d(-1.0, -1.25, -0.3), false);

        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(f[1], f[2], f[3]);
        GlStateManager.rotate(f[4], 0F, 1F, 0F);
        GlStateManager.rotate(f[5], 1F, 0F, 0F);
        GlStateManager.rotate(f[6], 0F, 0F, 1F);
        GlStateManager.scale(gun.scale, gun.scale, gun.scale);
        GlStateManager.rotate(90F, 0F, 1F, 0F);
        // move the grip point of the model to the origin
        GlStateManager.translate((8F - gun.gripX) / 16F, (8F - gun.gripY) / 16F, 0F);
        draw(mc, stack, gun.part("body"), 0F, 0F, 0F, 0F, 0F);
        draw(mc, stack, gun.part("cock"), gun.cockX, gun.cockY, f[13], 0F, 0F);
        draw(mc, stack, gun.part("frizzen"), gun.panX, gun.panY, f[14], 0F, 0F);
        draw(mc, stack, gun.part("rod"), 0F, 0F, 0F, f[15], f[16]);
        GlStateManager.popMatrix();

        if (f[17] > 0.5F) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(f[7], f[8] + 0.05F, f[9]);
            GlStateManager.scale(gun.scale, gun.scale, gun.scale);
            draw(mc, stack, gun.part(f[17] > 1.5F ? "patch" : "cart"), 0F, 0F, 0F, 0F, 0F);
            GlStateManager.popMatrix();
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    /** Draws one model part, rotated around a pivot (model units) and shifted. */
    private static void draw(Minecraft mc, ItemStack stack, ResourceLocation part, float px, float py,
                             float angle, float dx, float dy) {
        IBakedModel model = mc.getRenderItem().getItemModelMesher().getModelManager()
                .getModel(new ModelResourceLocation(part, "inventory"));
        GlStateManager.pushMatrix();
        GlStateManager.translate(dx / 16F, dy / 16F, 0F);
        if (angle != 0F) {
            float x = (px - 8F) / 16F, y = (py - 8F) / 16F;
            GlStateManager.translate(x, y, 0F);
            GlStateManager.rotate(angle, 0F, 0F, 1F);
            GlStateManager.translate(-x, -y, 0F);
        }
        mc.getRenderItem().renderItem(stack, model);
        GlStateManager.popMatrix();
    }

    /** Puts the hand of the player's arm (with their skin) at "hand", pointing away from "shoulder". */
    private static void arm(Minecraft mc, AbstractClientPlayer player, Vec3d hand, Vec3d shoulder, boolean right) {
        Vec3d d = hand.subtract(shoulder).normalize();
        RenderPlayer render = (RenderPlayer) mc.getRenderManager().<AbstractClientPlayer>getEntityRenderObject(player);
        mc.getTextureManager().bindTexture(player.getLocationSkin());
        boolean slim = "slim".equals(player.getSkinType());
        // centre of the arm box and its pivot height in the player model, in pixels
        float centre = right ? (slim ? -5.5F : -6F) : (slim ? 5.5F : 6F);
        float pivotY = slim ? 2.5F : 2F;

        GlStateManager.pushMatrix();
        GlStateManager.translate(hand.x, hand.y, hand.z);
        // turn the model's +Y axis (towards the hand) into direction d
        float angle = (float) Math.toDegrees(Math.acos(d.y));
        GlStateManager.rotate(angle, (float) d.z, 0F, (float) -d.x);
        GlStateManager.scale(0.52F, 1.73F, 0.52F);
        GlStateManager.translate(-centre / 16F, -(pivotY + 10F) / 16F, 0F);
        if (right) render.renderRightArm(player);
        else render.renderLeftArm(player);
        GlStateManager.popMatrix();
    }
}
