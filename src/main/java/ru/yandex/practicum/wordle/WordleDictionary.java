package ru.yandex.practicum.wordle;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class WordleDictionary {
    static final int WORD_LENGTH = 5;
    private static final String ALPHABET = "абвгдежзийклмнопрстуфхцчшщъыьэюя";

    private final Set<String> words;

    WordleDictionary(Collection<String> entries) {
        words = Set.copyOf(entries.stream()
                .map(WordleDictionary::normalize)
                .filter(WordleDictionary::isValidWord)
                .toList());
    }

    static String normalize(String word) {
        return word.strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    static boolean isValidWord(String word) {
        return word.length() == WORD_LENGTH
                && word.chars().allMatch(letter -> ALPHABET.indexOf(letter) >= 0);
    }

    boolean contains(String word) {
        return words.contains(word);
    }

    List<String> words() {
        return List.copyOf(words);
    }
}
