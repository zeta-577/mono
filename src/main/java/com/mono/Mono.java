package com.mono;

import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Mono extends TamableAnimal {
    public Mono(EntityType<? extends Mono> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14)
                .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(MonoMod.BANANA), false));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1, 6f, 2f));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean cliente = level().isClientSide();

        if (!isTame()) {
            if (!stack.is(MonoMod.BANANA)) return super.mobInteract(player, hand);
            if (!cliente) {
                stack.consume(1, player);
                if (random.nextInt(3) == 0) {
                    tame(player);
                    level().broadcastEntityEvent(this, (byte) 7); // corazones
                } else {
                    level().broadcastEntityEvent(this, (byte) 6); // humo
                }
            }
            return InteractionResult.sidedSuccess(cliente);
        }

        if (!isOwnedBy(player)) return super.mobInteract(player, hand);

        if (player.isShiftKeyDown()) {
            if (!cliente && player.getPassengers().isEmpty()) {
                setOrderedToSit(false);
                setInSittingPose(false);
                getNavigation().stop();
                if (startRiding(player, true)) avisar(player);
            }
        } else if (stack.is(MonoMod.BANANA) && getHealth() < getMaxHealth()) {
            if (!cliente) {
                stack.consume(1, player);
                heal(6);
            }
        } else if (!cliente) {
            setOrderedToSit(!isOrderedToSit());
            getNavigation().stop();
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    public void bajar(Player player) {
        stopRiding();
        moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        avisar(player);
    }

    // El jugador que carga al mono también tiene que enterarse
    private void avisar(Player player) {
        if (player instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetPassengersPacket(sp));
        }
    }

    @Override
    public void rideTick() {
        super.rideTick();
        if (getVehicle() instanceof Player player) {
            setYRot(player.yBodyRot);
            yBodyRot = player.yBodyRot;
            yHeadRot = player.yHeadRot;
            if (!level().isClientSide()) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 30, 1, false, false, true));
                // Cada tanto encuentra una banana
                if (random.nextInt(4000) == 0) {
                    spawnAtLocation(MonoMod.BANANA);
                }
            }
        }
    }

    // Lo acomoda sobre el hombro izquierdo
    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehiculo) {
        if (vehiculo instanceof Player player) {
            float giro = player.yBodyRot * ((float) Math.PI / 180f);
            return new Vec3(-Math.cos(giro) * 0.36, 0.4, -Math.sin(giro) * 0.36);
        }
        return super.getVehicleAttachmentPoint(vehiculo);
    }

    // En el hombro no estorba los clics ni recibe daño
    @Override
    public boolean isPickable() {
        return !(getVehicle() instanceof Player) && super.isPickable();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (getVehicle() instanceof Player) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otro) {
        return null;
    }
}
