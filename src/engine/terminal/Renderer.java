package engine.terminal;

import java.io.PrintStream;

public class Renderer {
    private final PrintStream output;

    public Renderer() { this(System.out); }

    public Renderer(PrintStream output) {
        this.output = output;
    }

    public void begin() {
        output.print(Ansi.HIDE_CURSOR);
        output.print(Ansi.CLEAR);
        output.print(Ansi.HOME);
        output.flush();
    }

    
    public void render(Screen screen) {
        StringBuilder frame = new StringBuilder();

        frame.append(Ansi.HOME);
        int previousColor = -1;

        for (int y = 0; y < screen.height(); y++) {
            for (int x = 0; x < screen.width(); x++) {

                Pixel pixel = screen.get(x, y);
                int color = pixel.foreground();

                if (color != previousColor) {
                    int r = (color >> 16) & 0xFF;
                    int g = (color >> 8) & 0xFF;
                    int b = color & 0xFF;

                    frame.append(Ansi.foreground(r, g, b));
                    previousColor = color;
                }

                frame.append(pixel.symbol());
            }

            if (y < screen.height() - 1) { frame.append('\n'); }
        }

        output.print(frame);
        output.flush();
    }


    public void clear() {
        output.print(Ansi.CLEAR);
        output.print(Ansi.HOME);
        output.flush();
    }

    public void color(int r, int g, int b) {
        output.print(Ansi.foreground(r, g, b));
        output.flush();
    }

    public void end() {
        output.print(Ansi.RESET);
        output.print(Ansi.SHOW_CURSOR);
        output.flush();
    }   
}
