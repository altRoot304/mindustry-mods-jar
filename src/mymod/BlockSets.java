package mymod;

import arc.graphics.Color;
import arc.util.Log;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.game.EventType.ClientLoadEvent;
import arc.Events;
import mindustry.mod.Mod;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.blocks.defense.MendProjector;
import mindustry.world.meta.BuildVisibility;

public class BlockSets extends Mod {
    public static Block testMender;

    public BlockSets() {
        Events.on(ClientLoadEvent.class, e ->
            Log.info("BlockSets loaded.")
        );
    }

    @Override
    public void loadContent() {
        // Keeps default ohno texture/icon while no PNG exists in sprites/
        testMender = new MendProjector("test-mender") {{
            // --- Core identity & placement ---
            size = 1; // 1 = 1x1 tile (8 world units)
            health = 220;
            armor = 0f;
            category = Category.effect;
            buildVisibility = BuildVisibility.shown;
            requirements(Category.effect, ItemStack.with(Items.copper, 25));

            // --- Mender behavior ---
            reload = 250f;          // ticks between heal pulses (60 ticks = 1 sec)
            range = 1f * 8f;        // heal radius in world units (tiles * 8f)
            healPercent = 6f;       // % of max health restored per pulse
            phaseBoost = 12f;       // extra range (in world units) when boosted
            phaseRangeBoost = 1f * 8f;
            useTime = 400f;         // ticks phase item lasts once consumed
            baseColor = Color.valueOf("84f491");
            phaseColor = Color.valueOf("ffd37f");

            // --- Power ---
            hasPower = true;
            consumesPower = true;
            consumePower(0.3f); // power/sec

            // --- Optional boost item (uncomment to test phase boosting) ---
            // consumeItem(Items.phaseFabric).boost();

            // --- Optional Block flags to experiment with ---
            // update = true;
            // solid = true;
            // destructible = true;
            // configurable = true;
            // saveConfig = true;
            // rotate = false;
            // teamPassable = false;
            // targetable = true;
            // underBullets = false;
            // floating = false;
            // buildCostMultiplier = 1f;
            // placeableLiquid = false;
            // squareSprite = true;
            // drawTeamOverlay = true;

            // --- Optional resource modules (uncomment to test storage/IO) ---
            // hasItems = true;
            // itemCapacity = 10;
            // hasLiquids = false;
            // liquidCapacity = 10f;
            // outputsPower = false;
            // conductivePower = false;

            // --- Optional effects & audio (uncomment to experiment) ---
            // healEffect = Fx.healBlockFull;
            // phaseEffect = Fx.overclocked;
            // updateEffect = Fx.heal;
            // updateEffectChance = 0.05f;
        }};
    }

    @Override
    public void init() {
        // Runs after all mods finish loadContent(); good for cross-mod checks.
        // Vars.content.blocks().each(b -> { ... });
    }
}
