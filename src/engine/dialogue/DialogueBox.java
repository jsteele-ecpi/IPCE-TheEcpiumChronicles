package engine.dialogue;

import engine.terminal.Pixel;
import engine.terminal.Screen;
import java.util.Objects;

public final class DialogueBox {

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public DialogueBox(int x, int y, int width, int height) {
        if (width < 4 || height < 4) {
            throw new IllegalArgumentException(
                "Dialogue box must be at least 4x4."
            );
        }

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void draw(Screen screen, String speaker, String dialogue) {
        Objects.requireNonNull(screen);

        drawBorder(screen);

        if (speaker != null && !speaker.isBlank()) {
            screen.write(x + 2, y + 1, speaker);
        }

        if (dialogue != null) {
            drawText(screen, dialogue);
        }
    }

    private void drawBorder(Screen screen) {
        screen.write(x, y,
            "+" + "-".repeat(width - 2) + "+");

        for (int row = 1; row < height - 1; row++) {
            screen.put(x, y + row, new Pixel('|'));
            screen.put(x + width - 1, y + row, new Pixel('|'));
        }

        screen.write(x, y + height - 1,
            "+" + "-".repeat(width - 2) + "+");
    }

    private void drawText(Screen screen, String text) {
        int maxWidth = width - 4;
        int maxLines = height - 4;

        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();

        int row = 0;

        for (String word : words) {
            if (row >= maxLines) {
                break;
            }

            if (line.length() > 0 &&
                line.length() + word.length() + 1 > maxWidth) {

                screen.write(x + 2, y + 3 + row, line.toString());
                row++;
                line.setLength(0);
            }

            if (line.length() > 0) {
                line.append(' ');
            }

            line.append(word);
        }

        if (row < maxLines && !line.isEmpty()) {
            screen.write(x + 2, y + 3 + row, line.toString());
        }
    }
}
