package mymod;

import arc.Events;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Log;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.mod.Mod;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.MendProjector;
import mindustry.world.blocks.production.Drill;
import mindustry.world.meta.BuildVisibility;

public class BlockSets extends Mod {
    public static Block testMender;
    public static Block rockScrapDrill;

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

        rockScrapDrill = new RockScrapDrill("rock-scrap-drill") {{
            // --- Cost & placement ---
            size = 1;
            health = 180;
            category = Category.production;
            buildVisibility = BuildVisibility.shown;
            requirements(Category.production, ItemStack.with(
                Items.copper, 6,
                Items.lead, 6
            ));

            // --- Drill speed & overdrive ---
            tier = 1;
            drillTime = 40f;            // ~Pulverizer pace for scrap (~1.51/s)
            hardnessDrillMultiplier = 0f;
            itemCapacity = 12;
            rotateSpeed = 4.5f;         // visual spin speed
            drawRim = false;            // no extra rim sprite while using ohno
            drawSpinSprite = false;     // keep ohno base, draw custom rotator below
            canOverdrive = true;

            // --- No power consumption ---
            hasPower = false;
            consumesPower = false;

            // --- Rock circle boost (6-tile radius, +5% per rock tile) ---
            rockRadiusTiles = 6;
            boostPerRock = 0.05f;

            // --- Optional Drill variables to experiment with ---
            // warmupSpeed = 0.015f;
            // drillEffect = Fx.mine;
            // drillEffectChance = 0.05f;
            // updateEffect = Fx.pulverizeSmall;
            // updateEffectChance = 0.02f;
            // armor = 0f;
            // buildCostMultiplier = 1f;
            // floating = false;
            // squareSprite = true;
            // drawTeamOverlay = true;
        }};
    }

    @Override
    public void init() {
        // Runs after all mods finish loadContent(); good for cross-mod checks.
    }

    public static class RockScrapDrill extends Drill {
        public int rockRadiusTiles = 6;
        public float boostPerRock = 0.05f;

        public RockScrapDrill(String name) {
            super(name);
            hasPower = false;
            consumesPower = false;
            update = true;
            solid = true;
        }

        public static boolean isAllowedFloor(Block floor) {
            return floor == Blocks.darksand || isRockFloor(floor);
        }

        public static boolean isRockFloor(Block floor) {
            return floor == Blocks.stone
                || floor == Blocks.crazedBuilderBlock // remove if unused
                || floor == Blocks.basalt
                || floor == Blocks.dacite
                || floor == Blocks.rhyolite
                || floor == Blocks.arkycite
                || floor == Blocks.ferricStone;
        }

        @Override
        public boolean canPlaceOn(Tile tile, Team team, int rotation) {
            if (tile == null) return false;
            return isAllowedFloor(tile.floor());
        }

        @Override
        public void drawPlace(int x, int y, int rotation, boolean valid) {
            super.drawPlace(x, y, rotation, valid);
            // Preview the 6-tile radius circle while placing
            Lines.stroke(1f, valid ? Pal.accent : Pal.remove);
            Lines.circle(x * Vars.tilesize, y * Vars.tilesize, rockRadiusTiles * Vars.tilesize);
            Draw.reset();
        }

        public class RockScrapDrillBuild extends DrillBuild {
            public int rockCount = 0;
            public float rockMultiplier = 1f;
            public float spinAngle = 0f;
            public float scanTimer = 0f;

            @Override
            public void created() {
                super.created();
                recountRocks();
            }

            public void recountRocks() {
                int count = 0;
                int r = rockRadiusTiles;
                int rSq = r * r;
                int cx = tile.x;
                int cy = tile.y;

                for (int dx = -r; dx <= r; dx++) {
                    for (int dy = -r; dy <= r; dy++) {
                        if (dx * dx + dy * dy > rSq) continue;
                        Tile t = Vars.world.tile(cx + dx, cy + dy);
                        if (t != null && isRockFloor(t.floor())) {
                            count++;
                        }
                    }
                }

                rockCount = count;
                rockMultiplier = 1f + (rockCount * boostPerRock);
            }

            @Override
            public void updateTile() {
                scanTimer += delta();
                if (scanTimer >= 30f) { // refresh every 0.5s in case terrain/mods change
                    scanTimer = 0f;
                    recountRocks();
                }

                // Keep drill mining scrap at Pulverizer-like speed + rock circle + overdrive
                float boost = rockMultiplier * timeScale;
                if (items.total() < itemCapacity && isAllowedFloor(tile.floor())) {
                    progress += edelta() * boost;
                    warmup = Mathf.lerpDelta(warmup, 1f, warmupSpeed);
                    spinAngle += rotateSpeed * boost * delta();

                    if (Mathf.chance(updateEffectChance * boost)) {
                        updateEffect.at(x + Mathf.range(4f), y + Mathf.range(4f));
                    }

                    if (progress >= drillTime) {
                        progress %= drillTime;
                        items.add(Items.scrap, 1);
                        drillEffect.at(x, y, Items.scrap.color);
                    }
                } else {
                    warmup = Mathf.lerpDelta(warmup, 0f, warmupSpeed);
                }

                dump(Items.scrap);
            }

            @Override
            public void draw() {
                // Keep ohno base draw from super, then layer a rotating drill indicator
                super.draw();

                Draw.color(Pal.accent);
                Lines.stroke(1.4f);
                Lines.poly(x, y, 6, 3.2f, spinAngle);
                Lines.lineAngle(x, y, spinAngle, 4f);
                Draw.reset();
            }
        }
    }
}
