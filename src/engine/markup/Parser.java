package engine.markup;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Parser {

    private Parser() {
    }

    public static List<String> read(Path path) throws IOException {
        List<String> source = Files.readAllLines(
            path,
            StandardCharsets.UTF_8
        );

        List<String> result = new ArrayList<>();

        for (String line : source) {

            if (line.startsWith("# ")) {
                result.add(line.substring(2));
            } else {
                result.add(line);
            }
        }

        return result;
    }
}

