package net.satisfy.bloomingnature.core.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.Map;

public final class RemovedBlocks {
    private static final String CRAGSTONE = "bloomingnature:cragstone";
    private static final Map<String, String> REPLACEMENTS = Map.of(
            "bloomingnature:cragstone_coal_ore", CRAGSTONE,
            "bloomingnature:cragstone_iron_ore", CRAGSTONE,
            "bloomingnature:cragstone_copper_ore", CRAGSTONE,
            "bloomingnature:cragstone_gold_ore", CRAGSTONE,
            "bloomingnature:cragstone_emerald_ore", CRAGSTONE);

    private RemovedBlocks() {
    }

    public static void replace(CompoundTag chunk) {
        ListTag sections = chunk.getList("sections", Tag.TAG_COMPOUND);
        for (int i = 0; i < sections.size(); i++) {
            CompoundTag section = sections.getCompound(i);
            if (!section.contains("block_states", Tag.TAG_COMPOUND)) {
                continue;
            }
            ListTag palette = section.getCompound("block_states").getList("palette", Tag.TAG_COMPOUND);
            for (int j = 0; j < palette.size(); j++) {
                CompoundTag state = palette.getCompound(j);
                String replacement = REPLACEMENTS.get(state.getString("Name"));
                if (replacement != null) {
                    state.putString("Name", replacement);
                }
            }
        }
    }
}
