package net.runicrituals.logic.runes.form;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.stream.Stream;

public class Dome extends FormRune {

    @Override
    public AABB getAABB() {
        Vec3 min = actionLocation.add((int) -radius, -1, (int) -radius);
        Vec3 max = actionLocation.add((int) radius + 1, (int) radius, (int) radius + 1);
        return new AABB(min, max);
    }

    @Override
    public String name() {
        return "Dome";
    }

    @Override
    public double applyEfficiencyToCost(double cost) {
        return cost * efficiency();
    }
    
    @Override
    public boolean isPositionInVolume(Vec3 pos) {
        return getAABB().contains(pos) && getPosition().distanceTo(pos) <= radius;
    }
}
