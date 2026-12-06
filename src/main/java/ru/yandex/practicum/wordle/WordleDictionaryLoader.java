package ru.yandex.practicum.wordle;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class WordleDictionaryLoader {
    private final PrintWriter log;

    WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    WordleDictionary load(Path path) throws IOException {
        List<String> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new FileReader(path.toFile(), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            if (line != null && line.startsWith("\uFEFF")) {
                line = line.substring(1);
            }
            while (line != null) {
                entries.add(line);
                line = reader.readLine();
            }
        }

        WordleDictionary dictionary = new WordleDictionary(entries);
        int size = dictionary.words().size();
        if (size == 0) {
            throw new IOException("В словаре нет подходящих слов: " + path);
        }
        log.printf("Словарь %s загружен, слов: %d%n", path, size);
        return dictionary;
    }
}
