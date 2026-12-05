package engine.terminal;

import java.io.PrintStream;

public class Renderer {
    private final PrintStream output;

    public Renderer() {
        this(System.out);
    }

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
        output.print(Ansi.HOME);
        output.print(screen.frame());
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
