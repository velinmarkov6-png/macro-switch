package com.example.macroswitch;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class XbowCart extends Module {
    private final Setting<Integer> delay = settings.getDefaultGroup().add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks between steps. Raise it if steps get skipped.")
        .defaultValue(2)
        .min(1)
        .sliderMax(10)
        .build()
    );

    private final int[] slots = new int[4]; // rail, cart, flint and steel, crossbow
    private BlockPos rail, fire;
    private int step, timer;

    public XbowCart() {
        super(MacroSwitchAddon.CATEGORY, "xbow-cart", "Look at the top of a block a few blocks away: rail, TNT cart, fire, shoot.");
    }

    @Override
    public void onActivate() {
        step = 0;
        timer = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.level == null) return;
        if (timer > 0) {
            timer--;
            return;
        }

        if (step == 0 && !prepare()) {
            toggle();
            return;
        }

        switch (step) {
            case 0 -> place(slots[0], rail.below());
            case 1 -> place(slots[1], rail);
            case 2 -> place(slots[2], fire.below());
            default -> {
                shoot();
                toggle();
                return;
            }
        }

        step++;
        timer = delay.get();
    }

    private boolean prepare() {
        slots[0] = find(Items.RAIL);
        slots[1] = find(Items.TNT_MINECART);
        slots[2] = find(Items.FLINT_AND_STEEL);
        slots[3] = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack)) slots[3] = i;
        }

        for (int slot : slots) {
            if (slot == -1) return fail("Need a rail, TNT minecart, flint and steel and a LOADED crossbow in your hotbar.");
        }

        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP) {
            return fail("Look at the top of a block.");
        }

        rail = hit.getBlockPos().above();

        // Find the block the arrow flies through just before it reaches the cart.
        Vec3 target = target();
        Vec3 eye = mc.player.getEyePosition();
        double distance = Math.hypot(eye.x - target.x, eye.z - target.z);
        if (distance < 2.5) return fail("Too close. Aim a bit further away.");

        fire = rail;
        for (double back = 0.6; back <= 1.5 && fire.equals(rail); back += 0.1) {
            fire = BlockPos.containing(target.lerp(eye, back / distance));
        }

        if (fire.equals(rail) || fire.getY() != rail.getY() || !mc.level.getBlockState(fire).isAir() || mc.level.getBlockState(fire.below()).isAir()) {
            return fail("No room for the fire. Aim at flat ground.");
        }
        return true;
    }

    private boolean fail(String message) {
        error(message);
        return false;
    }

    private int find(Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getItem(i).getItem() == item) return i;
        }
        return -1;
    }

    private Vec3 target() {
        return new Vec3(rail.getX() + 0.5, rail.getY() + 0.35, rail.getZ() + 0.5);
    }

    // Right-clicks the top of a block with the item in the given slot.
    private void place(int slot, BlockPos pos) {
        InvUtils.swap(slot, false);
        Vec3 top = new Vec3(pos.getX() + 0.5, pos.getY() + (pos.equals(rail) ? 0.1 : 1), pos.getZ() + 0.5);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(top, Direction.UP, pos, false));
    }

    private void shoot() {
        InvUtils.swap(slots[3], false);
        Vec3 target = target();
        mc.player.setYRot((float) Rotations.getYaw(target));
        mc.player.setXRot((float) Rotations.getPitch(target));
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }
}
