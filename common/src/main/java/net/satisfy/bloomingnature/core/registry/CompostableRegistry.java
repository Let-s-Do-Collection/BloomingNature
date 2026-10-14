package net.satisfy.bloomingnature.core.registry;

import net.satisfy.foundation.compostable.FoundationCompostables;

public class CompostableRegistry {
    public static void init() {
        for (WoodSet set : WoodSet.all()) {
            if (set.leaves != null) {
                FoundationCompostables.register(0.3F, set.leaves);
            }
            if (set.sapling != null) {
                FoundationCompostables.register(0.3F, set.sapling);
            }
        }
        FoundationCompostables.register(0.4F, ObjectRegistry.CATTAIL);
        FoundationCompostables.register(0.3F, ObjectRegistry.REED);
        FoundationCompostables.register(0.3F, ObjectRegistry.HYSSOP);
        FoundationCompostables.register(0.3F, ObjectRegistry.MOUNTAIN_SNOWBELL);
        FoundationCompostables.register(0.3F, ObjectRegistry.CARDINAL);
        FoundationCompostables.register(0.3F, ObjectRegistry.MOUNTAIN_LAUREL);
        FoundationCompostables.register(0.3F, ObjectRegistry.BIRD_OF_PARADISE);
        FoundationCompostables.register(0.3F, ObjectRegistry.WHITE_ORCHID);
        FoundationCompostables.register(0.3F, ObjectRegistry.DAPHNE);
        FoundationCompostables.register(0.3F, ObjectRegistry.BOTTLEBRUSHES);
        FoundationCompostables.register(0.3F, ObjectRegistry.BLUEBELL);
        FoundationCompostables.register(0.3F, ObjectRegistry.BEGONIE);
        FoundationCompostables.register(0.3F, ObjectRegistry.GOATSBEARD);
        FoundationCompostables.register(0.3F, ObjectRegistry.GENISTEAE);
        FoundationCompostables.register(0.3F, ObjectRegistry.FOXGLOVE_WHITE);
        FoundationCompostables.register(0.3F, ObjectRegistry.FOXGLOVE_PINK);
        FoundationCompostables.register(0.3F, ObjectRegistry.FREESIA_YELLOW);
        FoundationCompostables.register(0.3F, ObjectRegistry.FREESIA_PINK);
        FoundationCompostables.register(0.3F, ObjectRegistry.LUPINE_BLUE);
        FoundationCompostables.register(0.3F, ObjectRegistry.LUPINE_PURPLE);
        FoundationCompostables.register(0.3F, ObjectRegistry.DRY_BUSH);
        FoundationCompostables.register(0.3F, ObjectRegistry.DRY_GRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.DRY_BUSH_TALL);
        FoundationCompostables.register(0.3F, ObjectRegistry.ORANGE_LEAVES);
        FoundationCompostables.register(0.3F, ObjectRegistry.FLOATING_LEAVES);
        FoundationCompostables.register(0.3F, ObjectRegistry.SUNGRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.TALL_SUNGRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.ANEMONE);
        FoundationCompostables.register(0.3F, ObjectRegistry.AMARYLLIS);
        FoundationCompostables.register(0.3F, ObjectRegistry.GLADIOLUS);
        FoundationCompostables.register(0.3F, ObjectRegistry.MOSSGRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.FORSYTHIA);
        FoundationCompostables.register(0.3F, ObjectRegistry.RED_OAT_GRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.TALL_RED_OAT_GRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.SILKGRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.TALL_SILKGRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.PAMPAS_GRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.PRICKLY_PEAR_CACTUS);
        FoundationCompostables.register(0.3F, ObjectRegistry.BARREL_CACTUS);
        FoundationCompostables.register(0.3F, ObjectRegistry.SMALL_CACTUS);
        FoundationCompostables.register(0.3F, ObjectRegistry.JOE_PYE);
        FoundationCompostables.register(0.3F, ObjectRegistry.GOLDEN_ROD);
        FoundationCompostables.register(0.3F, ObjectRegistry.MUNSTEAD);
        FoundationCompostables.register(0.3F, ObjectRegistry.MYOSOTIS);
        FoundationCompostables.register(0.3F, ObjectRegistry.SUNFLOWER);
        FoundationCompostables.register(0.3F, ObjectRegistry.DESERT_LILY);
        FoundationCompostables.register(0.3F, ObjectRegistry.BLUFF_GRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.TALL_BLUFF_GRASS);
        FoundationCompostables.register(0.3F, ObjectRegistry.BLOOMING_OAK_SAPLING);
        FoundationCompostables.register(0.3F, ObjectRegistry.BLOOMING_OAK_LEAVES);
        FoundationCompostables.register(0.3F, ObjectRegistry.FEN_MOSS);
        FoundationCompostables.register(0.3F, ObjectRegistry.FEN_MOSS_CARPET);
        FoundationCompostables.register(0.3F, ObjectRegistry.FOREST_MOSS);
        FoundationCompostables.register(0.3F, ObjectRegistry.FOREST_MOSS_CARPET);
        FoundationCompostables.register(0.3F, ObjectRegistry.TALL_MOUNTAIN_LAUREL);
        FoundationCompostables.register(0.3F, ObjectRegistry.WILD_SUNFLOWER);
        FoundationCompostables.register(0.3F, ObjectRegistry.TALL_LUPINE_BLUE);
        FoundationCompostables.register(0.3F, ObjectRegistry.TALL_LUPINE_PURPLE);
    }
}
