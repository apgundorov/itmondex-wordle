package ru.yandex.practicum.wordle;

final class WordNotFoundInDictionary extends InvalidWordException {
    WordNotFoundInDictionary(String word) {
        super("Слова «" + word + "» нет в словаре.");
    }
}
