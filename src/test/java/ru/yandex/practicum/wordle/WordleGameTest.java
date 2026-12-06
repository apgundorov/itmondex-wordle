package ru.yandex.practicum.wordle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {
    private final WordleDictionary dictionary = new WordleDictionary(
            List.of("герой", "гонец", "касса", "маска", "кошка", "взлёт"));
    private final PrintWriter log = new PrintWriter(System.out, true);
    private WordleGame game;

    @BeforeEach
    void startGame() {
        game = new WordleGame(dictionary, "герой", log);
    }

    @Test
    void scoresExactPositionsBeforeMatchingRepeatedLetters() {
        assertEquals("+^-^-", WordleGame.score("гонец", "герой"));
        assertEquals("^++-+", WordleGame.score("касса", "маска"));
        assertEquals("+++++", WordleGame.score("касса", "касса"));
        assertEquals("-----", WordleGame.score("касса", "герой"));
    }

    @Test
    void rejectsInvalidInputWithoutSpendingAttempts() {
        for (String word : List.of("", "apple", "кот", "герой!")) {
            assertThrows(InvalidWordException.class, () -> game.guess(word));
        }
        assertThrows(WordNotFoundInDictionary.class, () -> game.guess("пилот"));
        assertEquals(6, game.remainingAttempts());
    }

    @Test
    void acceptsUppercaseAndYo() throws InvalidWordException {
        WordleGame gameWithYo = new WordleGame(dictionary, "взлет", log);
        assertEquals("+++++", gameWithYo.guess(" ВЗЛЁТ "));
        assertTrue(gameWithYo.isWon());
        assertTrue(gameWithYo.isFinished());
    }

    @Test
    void losesAfterSixValidGuesses() throws InvalidWordException {
        for (int attempt = 0; attempt < 6; attempt++) {
            assertFalse(game.isFinished());
            game.guess("гонец");
        }
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(0, game.remainingAttempts());
        assertThrows(IllegalStateException.class, () -> game.guess("герой"));
        assertThrows(IllegalStateException.class, game::hint);
    }

    @Test
    void hintsMatchAllPreviousFeedbackAndNeverRepeatPlayedWords() throws InvalidWordException {
        WordleGame maskGame = new WordleGame(dictionary, "маска", log);
        assertEquals("^++-+", maskGame.guess("касса"));
        assertEquals("маска", maskGame.hint());

        Set<String> played = new HashSet<>();
        while (!game.isFinished()) {
            String hint = game.hint();
            assertTrue(dictionary.contains(hint));
            assertTrue(played.add(hint));
            game.guess(hint);
        }
        assertTrue(game.isWon());
    }
}
