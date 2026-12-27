package be.seizoenen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class Climate {
    private static final ResourceKey<DamageType> ROOK = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(Seizoenen.ID, "rook"));

    static void tickPlayer(Player player) {
        Level level = player.level();
        if (level.isClientSide || player.tickCount % 20 != 0 || player.isCreative()
                || player.isSpectator() || !player.isAlive()
                || level.dimension() != Level.OVERWORLD) return;

        CompoundTag data = player.getPersistentData();
        float warmth = data.contains("szWarmte") ? data.getFloat("szWarmte") : 100;
        float smoke = data.getFloat("szRook");

        BlockPos pos = BlockPos.containing(player.getEyePosition());
        Room room = Room.find(level, pos);
        Season season = Season.of(level);

        boolean heated = false, smoky = false;
        if (room != null) {
            for (BlockPos stove : room.stoves()) {
                BlockState s = level.getBlockState(stove);
                if (!s.getValue(StoveBlock.LIT)) continue;
                heated = true;
                if (!StoveBlockEntity.hasChimney(level, stove)) smoky = true;
            }
        }

        float temp = season.temperature + (level.getBiome(pos).value().getBaseTemperature() - 0.8f) * 10;
        if (level.isNight()) temp -= 6;
        if (room != null) temp += 6;       // muren isoleren
        if (heated) temp += 22;

        if (temp < 10) {
            float loss = (10 - temp) / 12;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                if (player.getItemBySlot(slot).getItem() instanceof ArmorItem a
                        && a.getMaterial().equals(ArmorMaterials.LEATHER)) loss *= 0.8f;
            }
            warmth -= loss;
        } else {
            warmth += heated ? 5 : 2;
        }
        warmth = Math.clamp(warmth, 0, 100);
        smoke = Math.clamp(smoke + (smoky ? 5 : -10), 0, 100);

        if (warmth < 30) player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
        if (warmth <= 0) player.hurt(player.damageSources().freeze(), 1);
        if (smoke >= 50) player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
        if (smoke >= 75) player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
        if (smoke >= 100) {
            player.hurt(new DamageSource(level.registryAccess()
                    .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ROOK)), 3);
        }

        data.putFloat("szWarmte", warmth);
        data.putFloat("szRook", smoke);

        String text = season.label + " dag " + Season.day(level) + "  |  " + Math.round(temp) + "°C  |  Warmte "
                + Math.round(warmth) + "%";
        if (smoke > 0) text += "  |  ROOK " + Math.round(smoke) + "%";
        player.displayClientMessage(Component.literal(text), true);
    }
}
