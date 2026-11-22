package net.runicrituals.logic.runes.modifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.runicrituals.RunicRituals;
import net.runicrituals.logic.runes.CastingBlock;
import net.runicrituals.logic.runes.enums.CastTrigger;
import net.runicrituals.registries.RunicRitualsEntities;
import net.runicrituals.registries.entities.RitualBolt;

public class Bolt extends ModifierRune {
    @Override
    public CastTrigger preformModification(CastingBlock castingBlock, boolean applySideEffects) {
        castingBlock.intensity *= 5;
        if(!applySideEffects) return null;
        if(runeslateEntity.getLevel() == null) return CastTrigger.KILL_EXECUTION;
        if(runeslateEntity.getLevel().isClientSide()) return CastTrigger.KILL_EXECUTION;
        
        RitualBolt rb;
        Entity e = castingBlock.getBoundEntity();
        if(!(e instanceof LivingEntity livingEntity)) {
            rb = RunicRitualsEntities.RITUAL_BOLT.create(runeslateEntity.getLevel(), EntitySpawnReason.TRIGGERED);
            if(rb == null) return CastTrigger.KILL_EXECUTION;
            Projectile.spawnProjectile(
                rb,
                (ServerLevel) runeslateEntity.getLevel(),
                new ItemStack(Items.AMETHYST_SHARD),
                projectileEntity -> {
                    projectileEntity.shoot(0,1,0, 3, 1);
                }
            );
            rb.teleportTo(castingBlock.getForm().getPosition().x() + 0.5f, castingBlock.getForm().getPosition().y() + 0.5f, castingBlock.getForm().getPosition().z() + 0.5f);
            RunicRituals.LOGGER.info("Spawning Bolt");
        } else {
            rb = new RitualBolt(runeslateEntity.getLevel(), livingEntity, castingBlock.getRegulatingItem());
            Projectile.spawnProjectile(
                rb,
                (ServerLevel) runeslateEntity.getLevel(),
                new ItemStack(Items.AMETHYST_SHARD),
                projectileEntity -> projectileEntity.shootFromRotation(livingEntity, livingEntity.getXRot(), livingEntity.getYRot(), 0.0F, 3, 1)
            );
            RunicRituals.LOGGER.info("Spawning Bolt");
        }
        rb.setTriggerLocation(runeslateEntity.getBlockPos());
        return CastTrigger.BOLT_HIT;
    }
    
    @Override
    public double applyEfficiencyToCost(double cost) {
        return cost;
    }
    
    @Override
    public String name() {
        return "Bolt";
    }
}
