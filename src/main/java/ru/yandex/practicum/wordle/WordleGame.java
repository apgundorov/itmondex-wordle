package ru.yandex.practicum.wordle;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

final class WordleGame {
    private static final int MAX_ATTEMPTS = 6;
    private final WordleDictionary dictionary;
    private final String answer;
    private final PrintWriter log;
    private final List<String> candidates;
    private int remainingAttempts = MAX_ATTEMPTS;
    private boolean won;

    WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this(dictionary, randomWord(dictionary.words()), log);
    }

    WordleGame(WordleDictionary dictionary, String answer, PrintWriter log) {
        if (!dictionary.contains(answer)) {
            throw new IllegalArgumentException("Загаданного слова нет в словаре");
        }
        this.dictionary = dictionary;
        this.answer = answer;
        this.log = log;
        candidates = new ArrayList<>(dictionary.words());
    }

    String guess(String input) throws InvalidWordException {
        requireActive();
        String word = WordleDictionary.normalize(input);
        if (!WordleDictionary.isValidWord(word)) {
            throw new InvalidWordException("Введите слово из пяти русских букв.");
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary(word);
        }

        String feedback = score(word, answer);
        won = word.equals(answer);
        remainingAttempts--;
        // Каждое оставшееся слово должно давать ту же подсказку в роли ответа.
        candidates.removeIf(candidate -> !score(word, candidate).equals(feedback));
        if (candidates.isEmpty()) {
            throw new IllegalStateException("После хода не осталось вариантов ответа");
        }

        log.printf("Ход: %s %s, осталось попыток: %d, вариантов: %d%n",
                word, feedback, remainingAttempts, candidates.size());
        return feedback;
    }

    String hint() {
        requireActive();
        return randomWord(candidates);
    }

    boolean isFinished() {
        return won || remainingAttempts == 0;
    }

    boolean isWon() {
        return won;
    }

    int remainingAttempts() {
        return remainingAttempts;
    }

    String answer() {
        return answer;
    }

    private void requireActive() {
        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена");
        }
    }

    private static String randomWord(List<String> words) {
        if (words.isEmpty()) {
            throw new IllegalStateException("Нет слов для выбора");
        }
        return words.get(ThreadLocalRandom.current().nextInt(words.size()));
    }

    static String score(String guess, String answer) {
        int length = WordleDictionary.WORD_LENGTH;
        StringBuilder feedback = new StringBuilder("-".repeat(length));
        boolean[] used = new boolean[length];

        for (int i = 0; i < length; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                feedback.setCharAt(i, '+');
                used[i] = true;
            }
        }
        for (int i = 0; i < length; i++) {
            if (feedback.charAt(i) == '+') {
                continue;
            }
            for (int j = 0; j < length; j++) {
                if (!used[j] && guess.charAt(i) == answer.charAt(j)) {
                    feedback.setCharAt(i, '^');
                    used[j] = true;
                    break;
                }
            }
        }
        return feedback.toString();
    }
}
