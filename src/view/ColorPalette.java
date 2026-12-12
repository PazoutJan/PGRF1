package view;

public class ColorPalette {
    private static final int[] COLORS = {
            0x000000, //Black (index 0)
            0xFFFFFF, //White
            0xFF0000, //Red
            0x00FF00, //Green
            0x0000FF, //Blue
            0xFFFF00, //Yellow
            0xFF00FF, //Magenta
            0x00FFFF, //Cyan
            0x000000 //Black
    };

    public int getColor(int index) {
        if (index < 0 || index >= COLORS.length) {
            throw new IllegalArgumentException(
                    "Unknown color index: " + index
            );
        }

        return COLORS[index];
    }
}