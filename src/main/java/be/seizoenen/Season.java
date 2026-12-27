package be.seizoenen;

import net.minecraft.world.level.Level;

public enum Season {
    LENTE("Lente", 11, 0x7FD14A),
    ZOMER("Zomer", 23, 0x5FA830),
    HERFST("Herfst", 8, 0xC8782A),
    WINTER("Winter", -4, 0xA9A58C);

    public static final int DAYS = 8;   // dagen per seizoen

    public final String label;
    public final int temperature;
    public final int color;

    Season(String label, int temperature, int color) {
        this.label = label;
        this.temperature = temperature;
        this.color = color;
    }

    public static Season of(Level level) {
        return values()[(int) (level.getDayTime() / (24000L * DAYS) % 4)];
    }

    public static int day(Level level) {
        return (int) (level.getDayTime() / 24000L % DAYS) + 1;
    }
}
