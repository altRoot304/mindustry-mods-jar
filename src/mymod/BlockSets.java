package mymod;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Fx;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;

public class ShapeBlock extends Block {
    public enum Mode { DUMMY, GENERATOR, PULSE_CRAFTER, WALL_CORE }

    // Flip these defaults in code while prototyping
    public Mode defaultMode = Mode.DUMMY;
    public float powerOutput = 5f;       // power/tick equivalent via production efficiency
    public float pulseInterval = 120f;   // ticks

    public ShapeBlock(String name) {
        super(name);
        update = true;
        solid = true;
        configurable = true;
        saveConfig = true;
        hasPower = true;
        outputsPower = true;
        consumesPower = false;
        buildVisibility = BuildVisibility.shown;
        category = Category.effect;
        requirements(Category.effect, ItemStack.with());

        config(Integer.class, (ShapeBuild build, Integer idx) ->
            build.modeIndex = Mathf.mod(idx, Mode.values().length)
        );
    }

    public class ShapeBuild extends Building {
        public int modeIndex = defaultMode.ordinal();
        public float timer = 0f;

        public Mode mode() {
            return Mode.values()[Mathf.mod(modeIndex, Mode.values().length)];
        }

        @Override
        public void buildConfiguration(Table table) {
            Mode[] modes = Mode.values();
            for (int i = 0; i < modes.length; i++) {
                final int idx = i;
                table.button(modes[i].name(), () -> configure(idx)).row();
            }
        }

        @Override
        public Integer config() {
            return modeIndex;
        }

        @Override
        public void updateTile() {
            super.updateTile();
            switch (mode()) {
                case DUMMY -> {
                    // idle sandbox placeholder
                }
                case GENERATOR -> {
                    timer += delta();
                    if (timer >= 60f) {
                        timer = 0f;
                        Fx.steam.at(x, y);
                    }
                }
                case PULSE_CRAFTER -> {
                    timer += edelta();
                    if (timer >= pulseInterval) {
                        timer %= pulseInterval;
                        Fx.shockwave.at(x, y, Pal.accent);
                    }
                }
                case WALL_CORE -> {
                    // bump armor/health tuning on the Block class when testing defense
                }
            }
        }

        @Override
        public float getPowerProduction() {
            return mode() == Mode.GENERATOR ? powerOutput : 0f;
        }

        @Override
        public void draw() {
            super.draw();
            Color c = switch (mode()) {
                case DUMMY -> Color.lightGray;
                case GENERATOR -> Pal.power;
                case PULSE_CRAFTER -> Pal.accent;
                case WALL_CORE -> Pal.heal;
            };
            Lines.stroke(1.5f, c);
            Lines.rect(x - size * 4f, y - size * 4f, size * 8f, size * 8f);
            Draw.reset();
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(modeIndex);
            write.f(timer);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            modeIndex = read.i();
            timer = read.f();
        }
    }
}
