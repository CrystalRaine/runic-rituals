package net.runicrituals.registries.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.runicrituals.RunicRituals;
import net.runicrituals.logic.runes.enums.CastTrigger;
import net.runicrituals.registries.RunicRitualsEntities;
import net.runicrituals.registries.blocks.rune_slate.Runeslate;
import net.runicrituals.registries.blocks.rune_slate.RuneslateEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class RitualBolt extends Arrow {
    
    BlockPos triggerPos;
    
    public RitualBolt(Level level) {
        super(RunicRitualsEntities.RITUAL_BOLT, level);
    }
    
    public RitualBolt(Level level, LivingEntity owner, ItemStack firedFromWeapon) {
        super(level, owner, new ItemStack(Items.AMETHYST_SHARD), firedFromWeapon);
    }
    
    @Override
    public boolean canUsePortal(final boolean ignorePassenger) {
        return false;
    }
    
    @Override
    protected @NonNull ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.AMETHYST_SHARD);
    }
    
    @Override
    protected void tickDespawn() {
        this.kill((ServerLevel) this.level());
    }
    
    @Override
    public void kill(@NonNull ServerLevel level) {
        hitEffect(this.position());
        super.kill(level);
    }
    
    private void hitEffect(Vec3 pos) {
        RunicRituals.LOGGER.info("Bolt Impacts");
        if(triggerPos == null) return;
        RuneslateEntity rse = Runeslate.getBlockEntity(level(), triggerPos);
        if(rse == null) return;
        if(rse.getAnchor() == null) return;
//        level().explode(this.getOwner(), pos.x(), pos.y(), pos.z(), 5, Level.ExplosionInteraction.TNT);
        rse.getAnchor().triggerCastingBlock(CastTrigger.BOLT_HIT, triggerPos, pos);
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult hitResult) {
        Entity entity = hitResult.getEntity();
        hitEffect(entity.position());
        
    }
    
    protected void onHitBlock(final BlockHitResult hitResult) {
        hitEffect(Vec3.atCenterOf(hitResult.getBlockPos()));
    }
    
    public void setTriggerLocation(BlockPos blockPos) {
        this.triggerPos = blockPos;
    }
}
