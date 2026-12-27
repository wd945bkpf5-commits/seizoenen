package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Rechtsklik op de kachel of de schouw om het roet te vegen. */
public class BrushItem extends Item {
    public BrushItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        while (level.getBlockState(pos).is(Seizoenen.SCHOUW.get())) pos = pos.below();
        if (!(level.getBlockEntity(pos) instanceof StoveBlockEntity stove)) return InteractionResult.PASS;
        if (!level.isClientSide && ctx.getPlayer() != null) {
            stove.sweep();
            level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1f, 0.8f);
            ctx.getItemInHand().hurtAndBreak(1, ctx.getPlayer(), LivingEntity.getSlotForHand(ctx.getHand()));
            ctx.getPlayer().displayClientMessage(Component.literal("De schouw is geveegd."), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
