import engine.launch.TermLaunch;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;

public class Main {

    private static final String DEBUG = "--debug";
    private static final String TERMINAL_CHILD = "--terminal-child";

    public static void main(String[] args) {

        if (Arrays.asList(args).contains(DEBUG)
            || Arrays.asList(args).contains(TERMINAL_CHILD)) {

            try {
                Game game = new Game();
                game.start();
            } catch (IOException | InterruptedException e) {
                System.err.println("Error occurred while starting the game: " + e.getMessage());
            }
        }

        try {
            launchGame();
        } catch (IOException e) {
            System.err.println(
                "Unable to launch IPCE terminal: " + e.getMessage()
            );
        }
    }

    private static void launchGame() throws IOException {

        String java = Path.of(
            System.getProperty("java.home"),
            "bin",
            "java.exe"
        ).toString();

        String classpath = System.getProperty("java.class.path");

        new TermLaunch(TermLaunch.Mode.WINDOW)
            .title("IPCE: The Ecpium Chronicles")
            .directory(Path.of("."))
            .command(
                "cmd.exe",
                "/c",
                "chcp 65001 >nul && \"" + java + "\" "
                    + "-Dfile.encoding=UTF-8 "
                    + "-Dstdout.encoding=UTF-8 "
                    + "-Dstderr.encoding=UTF-8 "
                    + "-cp \"" + classpath + "\" "
                    + Main.class.getName() + " "
                    + TERMINAL_CHILD
            )
            .launch();
    }
}
