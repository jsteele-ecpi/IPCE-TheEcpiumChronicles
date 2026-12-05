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

            // try {
            //     Game game = new Game();
            //     game.start();
            // } catch (IOException | InterruptedException e) {
            //     System.err.println("Error occurred while starting the game: " + e.getMessage());
            // }

            try (engine.input.WinInput input = new engine.input.WinInput()) {

                System.out.println("Press keys. ESC exits.");

                while (true) {

                    int key = input.poll();
                    if (key == 27) { break; }
                    if (key != -1) { System.out.println("Key: " + key); }
                    Thread.sleep(16);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return;
        }

        try {
            launchGame();
        } catch (IOException e) {
            System.err.println(
                "Unable to launch IPCE terminal: " + e.getMessage()
            );
        }
    } //end main()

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
                    //ignore native access warnings
                    + "--enable-native-access=ALL-UNNAMED "
                    //Use UTF-8 encoding for input/output streams
                    + "-Dfile.encoding=UTF-8 "
                    + "-Dstdout.encoding=UTF-8 "
                    + "-Dstderr.encoding=UTF-8 "
                    //Set the classpath and main class
                    + "-cp \"" + classpath + "\" "
                    + Main.class.getName() + " "
                    //Pass the terminal child argument; indicates child process
                    + TERMINAL_CHILD
            )
            .launch(); // fire it up!
    }
}
