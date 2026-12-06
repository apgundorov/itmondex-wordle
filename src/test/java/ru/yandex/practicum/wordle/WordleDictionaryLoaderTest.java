package ru.yandex.practicum.wordle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {
    @TempDir
    Path directory;

    private final WordleDictionaryLoader loader =
            new WordleDictionaryLoader(new PrintWriter(System.out, true));

    @Test
    void loadsUtf8WithBomAndMixedLineEndings() throws IOException {
        Path path = Files.writeString(directory.resolve("words.txt"), "\uFEFFШЁПОТ\r\nкот\n");
        assertEquals(List.of("шепот"), loader.load(path).words());
    }

    @Test
    void reportsMissingAndUnusableDictionaries() throws IOException {
        assertThrows(IOException.class, () -> loader.load(directory.resolve("missing.txt")));
        Path path = Files.writeString(directory.resolve("words.txt"), "кот\napple\n");
        assertThrows(IOException.class, () -> loader.load(path));
    }
}
