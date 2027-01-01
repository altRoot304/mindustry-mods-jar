package mymod;

import arc.Events;
import arc.util.Log;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.mod.Mod;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.blocks.production.GenericCrafter;
import mymod.blocks.PulseCrafter;

public class MyBlocksMod extends Mod {
    public static Block reinforcedCopperWall;
    public static Block alloyKiln;
    public static Block pulseCrafter;

    public MyBlocksMod() {
        Events.on(ClientLoadEvent.class, e ->
            Log.info("Loaded " + modInfo() + " on client.")
        );
    }

    @Override
    public void loadContent() {
        // 1. Simple built-in block subclass (Wall)
        reinforcedCopperWall = new Wall("reinforced-copper-wall") {{
            requirements(Category.defense, ItemStack.with(Items.copper, 12));
            health = 900;
            armor = 4f;
            buildCostMultiplier = 1.2f;
            size = 1;
        }};

        // 2. Configured producer (GenericCrafter)
        alloyKiln = new GenericCrafter("alloy-kiln") {{
            requirements(Category.crafting, ItemStack.with(
                Items.copper, 45,
                Items.lead, 30,
                Items.graphite, 25
            ));
            health = 320;
            size = 2;
            craftTime = 45f; // ticks (60 ticks = 1 second)
            hasItems = true;
            hasPower = true;
            outputsItems = true;
            itemCapacity = 16;

            consumePower(1.5f); // power/sec
            consumeItems(ItemStack.with(Items.coal, 1, Items.sand, 2));
            outputItem = new ItemStack(Items.silicon, 2);

            craftEffect = Fx.smelt;
            updateEffect = Fx.coalSmelt;
        }};

        // 3. Custom Block subclass with per-tile build logic
        pulseCrafter = new PulseCrafter("pulse-crafter") {{
            requirements(Category.crafting, ItemStack.with(
                Items.lead, 60,
                Items.silicon, 40
            ));
            health = 450;
            size = 2;
            pulseInterval = 180f;
            consumePower(2.0f);
        }};
    }

    @Override
    public void init() {
        // Runs after all mods' content is loaded; safe place to cross-reference
        // other mods' Blocks/Items via Vars.content.getByName(...)
        if (Blocks.coreShard != null) {
            Log.info("Core shard available; post-content init complete.");
        }
    }

    private String modInfo() {
        return meta != null ? meta.displayName : "my-blocks-mod";
    }
}
