package net.runicrituals.logic.runes.form;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.runicrituals.RunicRituals;
import net.runicrituals.logic.runes.Rune;
import net.runicrituals.logic.runes.enums.RuneType;
import net.runicrituals.registries.blocks.ritual_anchor.RitualAnchor;
import net.runicrituals.registries.blocks.rune_slate.Runeslate;

import java.util.List;
import java.util.stream.Stream;

import static net.runicrituals.logic.util.Math.*;


/**
 * provides default behavior for FormRunes, as well as an interface for them to be used.
 * basic forms will likely only need to override (at most) name(), getAABB(), getAllBlocks(), and getEntities()
 * cubic forms will not need to override getEntities(), or getAllBlocks(), as they will be fine with the default
 * as they use getAABB as a base definition.
 * non-cubic forms should override getAABB to be the encompassing bounding box, and should then override the above noted
 * methods in order to filter that volume.
 */
public abstract class FormRune extends Rune implements Cloneable{

    Level level;

    Vec3 actionLocation;
    float radius;

    public void setProperties(Level level, float radius) {
        this.level = level;
        this.radius = radius;
    }
    
    /**
     * gets the AABB that tightly contains the volume (spheres for example should be contained entirely within the AABB, with the axis points touching the edge of the AABB).
     * prism types should override, while non-cubics only should if the cube can be reduced.
     */
    public AABB getAABB() {
        Vec3 min = actionLocation.add(-radius, -radius, -radius);
        Vec3 max = actionLocation.add(radius + 1, radius + 1, radius + 1);
        return new AABB(min, max);
    }
    
    /**
     * depends on {@code isPositionInVolume()} and {@code getAABB()} by default, generally does not need to be overridden
     */
    public BlockPos getBlockTarget() {
        BlockPos pos = BlockPos.containing(getPosition());
        AABB aabb = getAABB();
        
        int AABBXSize = (int) aabb.getXsize();
        int AABBYSize = (int) aabb.getYsize();
        int AABBZSize = (int) aabb.getZsize();
        
        BlockPos ret;
        BlockPos random;
        int iter = 0;
        do {
            Vec3i prb = pseudorandomBijection(AABBXSize, AABBYSize, AABBZSize, (int) pos.asLong(), runeslateEntity.getProceduralIndex());
            if(prb == null) return null;
            
            random = new BlockPos(prb);
            ret = random.offset(BlockPos.containing(aabb.getMinPosition()));
            
            iter++;
            // so long as isPositionInVolume contains at least one point, this *is* deterministic, and is guaranteed to hit eventually since pseudorandomBijection hits all points in volume before repeating.
            // if aabb is smaller than 1 block / doesn't contain any blocks, simply return 0,0,0.
        } while (iter < 5 && !isPositionInVolume(Vec3.atLowerCornerWithOffset(ret,0.90f,0.90f,0.90f)));// && !(random.getX() == 0 && random.getY() == 0 && random.getZ() == 0));
        return ret;
    }
    
    /**
     * depends on {@code getAABB()} by default, for non-cubic volumes, should be overridden
     */
    public boolean isPositionInVolume(Vec3 pos) {
        return getAABB().contains(pos);
    }
    
    /**
     * depends on {@code isPositionInVolume()} by default, for non-cubic volumes, should not be overridden
     */
    public List<Entity> getTargetEntities() {
        return level.getEntities(null, getAABB()).stream().filter(entity -> isPositionInVolume(entity.position())).toList();
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    @Override
    public RuneType getType() {
        return RuneType.FORM;
    }

    public void setPosition(Vec3 actionLocation) {
        this.actionLocation = actionLocation;
    }

    public Vec3 getPosition() {
        return actionLocation;
    }

    @Override
    public FormRune clone() {
        try {
            FormRune clone = (FormRune) super.clone();
            clone.actionLocation = new Vec3(actionLocation.x, actionLocation.y, actionLocation.z);
            clone.radius = radius;
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
    
    public int getContainedBlockCount() {
        AABB aabb = getAABB();
        
        return (int) (aabb.getXsize() * aabb.getYsize() * aabb.getZsize());
    }
}
