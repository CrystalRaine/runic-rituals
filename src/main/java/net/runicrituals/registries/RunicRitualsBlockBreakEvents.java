package net.runicrituals.registries;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.runicrituals.registries.blocks.ritual_anchor.RitualAnchorEntity;

public class RunicRitualsBlockBreakEvents {
    
    public static void registerBlockBreakEvents() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity)-> {
            if(state.is(RunicRitualsBlocks.RITUAL_ANCHOR) && blockEntity != null) {
                ((RitualAnchorEntity)blockEntity).delink();
            }
            return true;
        });
    }
}
