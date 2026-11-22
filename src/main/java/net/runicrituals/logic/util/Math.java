package net.runicrituals.logic.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class Math {

    public static Vec3 blockPosToVec3(BlockPos bp) {
        return new Vec3(bp.getX(), bp.getY(), bp.getZ());
    }

    public static BlockPos vec3ToBlockPosition(Position position) {
        return new BlockPos((int)position.x() - 1, (int)(position.y()), (int)position.z());
    }

    public static <T> T getRandom(RandomSource random, List<T> list) {
        int bound = list.size();
        if(!(bound > 0)) return null;
        int index = random.nextInt(bound);
        return list.get(index);
    }

    public static BlockPos delta(BlockPos a, BlockPos b) {
        return new BlockPos(a.getX() - b.getX(), a.getY() - b.getY(), a.getZ() - b.getZ());
    }
    
    /**
     * equivalent to creating a list of Vec3i (from all permutations in the given volume 0->max-1), shuffling it with
     * the given seed, then returning the value at the given index.
     * much, much faster though.
     * @param xMax max X value
     * @param yMax max Y value
     * @param zMax max Z value
     * @param seed random seed to use
     * @param index index to grab
     * @return a random (x,y,z) in the volume between (0,0,0) inclusive, and (xMax, yMax, zMax) exclusive
     */
    public static Vec3i pseudorandomBijection(int xMax, int yMax, int zMax, int seed, int index) {
        int linearMax = xMax * yMax * zMax;
        if(linearMax == 0) return null;
        index = index % linearMax;
        int linearValue = pseudorandomBijection(linearMax, seed, index);
        
        int x = linearValue % xMax;
        linearValue = linearValue / xMax;
        int y = linearValue % yMax;
        linearValue = linearValue / yMax;
        int z = linearValue % zMax;
        
        return new Vec3i(x,y,z);
    }
    
    /**
     * <a href="https://andrew-helmer.github.io/permute/">more thorough article on this function</a>
     * Andrew Kensler’s hash-based permutation - a stateless pseudorandom bijection. that is to say, if you iterate
     * {@code index} over {@code 0}->{@code max - 1}, you will get a series of random points between {@code 0} and {@code max - 1},
     * that do not repeat, hit every single point {@code 0}->{@code max - 1}, and for the same input (seed and index) you will get the same {@code return}.
     * @param max maximum output value
     * @param seed randomness seed
     * @param index index for bijection
     * @return a random number between 0 and max, that will not repeat or miss a point for all other values of index.
     */
    public static int pseudorandomBijection(int max, int seed, int index) {
        if (max <= 1) return 0;
        
        int mask = max - 1;
        mask |= mask >>> 1;
        mask |= mask >>> 2;
        mask |= mask >>> 4;
        mask |= mask >>> 8;
        mask |= mask >>> 16;
        
        int i = index;
        do {
            i ^= seed;
            i *= 0xe170893d;
            i ^= seed >>> 16;
            i ^= (i & mask) >>> 4;
            i ^= seed >>> 8;
            i *= 0x0929eb3f;
            i ^= seed >>> 23;
            i ^= (i & mask) >>> 1;
            i *= 1 | (seed >>> 27);
            i *= 0x6935fa69;
            i ^= (i & mask) >>> 11;
            i *= 0x74dcb303;
            i ^= (i & mask) >>> 2;
            i *= 0x9e501cc3;
            i ^= (i & mask) >>> 2;
            i *= 0xc860a3df;
            i &= mask;
            i ^= i >>> 5;
        } while (i >= max);
        return i;
    }
    

}
