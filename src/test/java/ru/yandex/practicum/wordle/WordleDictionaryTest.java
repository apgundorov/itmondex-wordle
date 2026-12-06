package ru.yandex.practicum.wordle;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {
    @Test
    void normalizesFiltersAndDeduplicatesEntries() {
        WordleDictionary dictionary = new WordleDictionary(
                List.of("  ВЗЛЁТ ", "взлет", "герой", "арбуз!", "кот", "apple", "арбуz", ""));
        assertEquals(2, dictionary.words().size());
        assertTrue(dictionary.contains("взлет"));
        assertTrue(dictionary.contains("герой"));
    }

    @Test
    void checksLettersAndLength() {
        assertTrue(WordleDictionary.isValidWord("съезд"));
        assertFalse(WordleDictionary.isValidWord("кот"));
        assertFalse(WordleDictionary.isValidWord("арбуz"));
        assertFalse(WordleDictionary.isValidWord("ар бу"));
    }
}
