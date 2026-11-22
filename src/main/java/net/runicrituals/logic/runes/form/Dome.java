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
        Vec3 min = actionLocation.add((int) -radius, 0, (int) -radius);
        Vec3 max = actionLocation.add((int) radius, (int) radius, (int) radius);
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
    public int getContainedBlockCount() {
        int count = 0;
        Vec3 center = getPosition();
        double rSq = radius * radius;
        int minY = (int) Math.floor(center.y);
        int maxY = (int) Math.floor(center.y + radius);
        
        for (int y = minY; y <= maxY; y++) {
            double dy = y + 0.5 - center.y;
            double dySq = dy * dy;
            
            if (dySq > rSq) continue;
            
            double sliceRadius = Math.sqrt(rSq - dySq);
            
            int minX = (int) Math.floor(center.x - sliceRadius);
            int maxX = (int) Math.floor(center.x + sliceRadius);
            
            for (int x = minX; x <= maxX; x++) {
                double dx = x + 0.5 - center.x;
                double dxSq = dx * dx;
                
                if (dxSq + dySq > rSq) continue;
                
                double remainingSq = rSq - (dxSq + dySq);
                int zRange = (int) Math.floor(Math.sqrt(remainingSq));
                int zCenter = (int) Math.floor(center.z);
                
                int columnCount = 0;
                for (int z = zCenter - zRange - 1; z <= zCenter + zRange + 1; z++) {
                    if (center.distanceTo(new Vec3(x + 0.5, y + 0.5, z + 0.5)) <= radius) {
                        columnCount++;
                    }
                }
                count += columnCount;
            }
        }
        
        return count;
    }
    
    @Override
    public boolean isPositionInVolume(Vec3 pos) {
        return getAABB().contains(pos) && getPosition().distanceTo(pos) <= radius;
    }
}
