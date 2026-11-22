package net.runicrituals.logic.runes.form;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Sheet extends FormRune {

    /**
     * override for a flat "sheet" aabb
     * @return AABB for the volume
     */
    @Override
    public AABB getAABB() {
        Vec3 min = actionLocation.add(-radius, -1, -radius);
        Vec3 max = actionLocation.add(radius + 1, 0, radius + 1);
        return new AABB(min, max);
    }

    @Override
    public double applyEfficiencyToCost(double cost) {
        return cost * efficiency();
    }

    @Override
    public String name() {
        return "Sheet";
    }
    
}
