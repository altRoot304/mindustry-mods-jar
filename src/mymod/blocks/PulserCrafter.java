package mymod.blocks;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.gen.Building;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;

public class PulseCrafter extends Block {
    public float pulseInterval = 120f;

    public PulseCrafter(String name) {
        super(name);
        update = true;
        solid = true;
        sync = true; // important if you ever test multiplayer
        hasPower = true;
        buildVisibility = BuildVisibility.shown;
        category = Category.crafting;
    }

    public class PulseCrafterBuild extends Building {
        public float charge = 0f;

        @Override
        public void updateTile() {
            super.updateTile();

            if (efficiency > 0f) {
                charge += delta() * efficiency;
                if (charge >= pulseInterval) {
                    charge %= pulseInterval;
                    Fx.shockwave.at(x, y, Color.cyan);
                }
            } else {
                charge = Mathf.lerpDelta(charge, 0f, 0.05f);
            }
        }

        @Override
        public void draw() {
            super.draw();

            float progress = Mathf.clamp(charge / pulseInterval);
            Draw.color(Color.cyan, progress * 0.7f);
            Fill.square(x, y, (size * tilesize) * 0.18f * progress);
            Draw.reset();
        }
    }
}
