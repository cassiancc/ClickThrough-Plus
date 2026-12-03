package cc.cassian.clickthrough.helpers;

import cc.cassian.asphodel.Platform;
import cc.cassian.asphodel.tags.CommonBlockTags;
import cc.cassian.asphodel.tags.CommonItemTags;
import cc.cassian.clickthrough.ClickThrough;
import cc.cassian.clickthrough.compat.FastItemFramesCompat;
import cc.cassian.clickthrough.config.ModLists;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import static cc.cassian.clickthrough.ClickThrough.*;


public class ModHelpers {

    static boolean hasBeenToggled = false;
    public static void handleKeybind(Minecraft minecraft) {
        if (onoff.isDown()) {
            if (!hasBeenToggled) {
				setActive(!CONFIG.isActive);
                hasBeenToggled = true;
            }
        } else {
            hasBeenToggled = false;
        }
    }

    public static boolean isTaggedAsContainer(BlockState state) {
        var stack = state.getBlock().asItem().getDefaultInstance();
        return state.is(CommonBlockTags.CHESTS) || state.is(BlockTags.GUARDED_BY_PIGLINS) || stack.is(CommonItemTags.CHESTS) || state.is(CommonBlockTags.BARRELS)  || stack.is(CommonItemTags.BARRELS);
    }

    public static boolean isClickableBlockAt(BlockPos pos, ClientLevel world) {
        if (!CONFIG.onlycontainers) {
            return true;
        }
        BlockEntity entity = world.getBlockEntity(pos);
        var state = world.getBlockState(pos);
        if (entity instanceof BaseContainerBlockEntity)
            return true;
        return ModHelpers.isTaggedAsContainer(state) || ModLists.containers.contains(state.getBlock());
    }

    public static HitResult switchCrosshairTarget(HitResult crosshairTarget, LocalPlayer player, ClientLevel world) {
        if (!CONFIG.isActive) {
            return crosshairTarget;
        }
        ClickThrough.isDyeOnSign = false;
        if (crosshairTarget != null) {
            if (crosshairTarget.getType() == HitResult.Type.ENTITY && ((EntityHitResult) crosshairTarget).getEntity() instanceof ItemFrame itemFrame) {
                // copied from AbstractDecorationEntity#canStayAttached
                BlockPos attachedPos = itemFrame.getPos().offset(getOpposite(itemFrame.getDirection()));
                // System.out.println("Item frame attached to "+state.getBlock().getTranslationKey()+" at "+blockPos.toShortString());
                if (!player.isShiftKeyDown() && isClickableBlockAt(attachedPos, world)) {
                    return new BlockHitResult(crosshairTarget.getLocation(), itemFrame.getDirection(), attachedPos, false);
                }
            }
            else if (crosshairTarget instanceof BlockHitResult blockHitResult) {
                BlockPos blockPos = blockHitResult.getBlockPos();
                BlockState state = world.getBlockState(blockPos);
                Block block = state.getBlock();
                if (block instanceof WallSignBlock) {
                    BlockPos attachedPos = blockPos.offset(getOpposite(state.getValue(WallSignBlock.FACING)));
                    if (!isClickableBlockAt(attachedPos, world)) {
                        return crosshairTarget;
                    }
                    BlockEntity entity = world.getBlockEntity(blockPos);
                    if (!(entity instanceof SignBlockEntity)) {
                        return crosshairTarget;
                    }

                    Item item = player.getItemInHand(InteractionHand.MAIN_HAND).getItem();
                    if (item instanceof DyeItem || item == Items.GLOW_INK_SAC) {
                        if (CONFIG.sneaktodye) {
                            ClickThrough.isDyeOnSign = true;                // prevent sneaking from cancelling the interaction
                            if (!player.isShiftKeyDown()) {
                                return new BlockHitResult(crosshairTarget.getLocation(), blockHitResult.getDirection(), attachedPos, false);
                            }
                        }
                    } else {
                        if (!player.isShiftKeyDown()) {
                            return new BlockHitResult(crosshairTarget.getLocation(), blockHitResult.getDirection(), attachedPos, false);
                        }
                    }
                } else if (block instanceof WallBannerBlock) {
                    BlockPos attachedPos = blockPos.offset(getOpposite(state.getValue(WallBannerBlock.FACING)));
                    if (ModHelpers.isClickableBlockAt(attachedPos, world)) {
                        return new BlockHitResult(crosshairTarget.getLocation(), blockHitResult.getDirection(), attachedPos, false);
                    }
                }
                else if (Platform.INSTANCE.isLoaded("fastitemframes")) {
                    return FastItemFramesCompat.passthrough(block, state, blockPos, world, crosshairTarget, player);
                }
            }
        }
        return crosshairTarget;
    }

    public static Vec3i getOpposite(Direction direction) {
        return direction.getOpposite().getUnitVec3i();
    }
}
