package org.example;

import java.awt.Color;
import java.util.Collection;
import java.util.Random;

final class TagColorGenerator {

    private static final int MIN_COLOR_COMPONENT = 64;
    private static final int COLOR_COMPONENT_RANGE = 190;

    private TagColorGenerator() {
    }

    static String generateNewColor(Collection<String> existingColors) {
        Random random = new Random();
        String color;

        do {
            int red = MIN_COLOR_COMPONENT
                    + random.nextInt(COLOR_COMPONENT_RANGE);
            int green = MIN_COLOR_COMPONENT
                    + random.nextInt(COLOR_COMPONENT_RANGE);
            int blue = MIN_COLOR_COMPONENT
                    + random.nextInt(COLOR_COMPONENT_RANGE);

            color = colorToHEX(new Color(red, green, blue));
        } while (existingColors.contains(color));

        return color;
    }

    static String colorToHEX(Color color) {
        return String.format("#%02X%02X%02X",
                color.getRed(),
                color.getGreen(),
                color.getBlue());
    }
}
