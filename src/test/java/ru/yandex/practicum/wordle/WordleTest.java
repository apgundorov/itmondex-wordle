package ru.yandex.practicum.wordle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private WordleGame game;
    private StringWriter console;

    @BeforeEach
    void startGame() {
        WordleDictionary dictionary = new WordleDictionary(List.of("герой"));
        game = new WordleGame(dictionary, new PrintWriter(System.out, true));
        console = new StringWriter();
    }

    @Test
    void promptsAgainAfterInvalidInputAndPlaysHintOnEnter() throws IOException {
        play("hello\nпилот\n\n");
        assertTrue(console.toString().contains("Введите слово из пяти русских букв."));
        assertTrue(console.toString().contains("Слова «пилот» нет в словаре."));
        assertTrue(console.toString().contains("+++++"));
        assertTrue(console.toString().contains("Загаданное слово: герой"));
        assertTrue(game.isWon());
        assertEquals(5, game.remainingAttempts());
    }

    @Test
    void stopsOnEndOfInput() throws IOException {
        play("");
        assertTrue(console.toString().contains("Ввод завершён."));
        assertEquals(6, game.remainingAttempts());
    }

    private void play(String lines) throws IOException {
        Wordle.play(game, new BufferedReader(new StringReader(lines)), new PrintWriter(console, true));
    }
}
