package ru.yandex.practicum.wordle;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class Wordle {
    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(
                new FileWriter("wordle.log", StandardCharsets.UTF_8, true), true)) {
            try {
                Path path = Path.of(args.length == 0 ? "dictionary.txt" : args[0]);
                WordleDictionary dictionary = new WordleDictionaryLoader(log).load(path);
                BufferedReader input = new BufferedReader(
                        new InputStreamReader(System.in, StandardCharsets.UTF_8));
                play(new WordleGame(dictionary, log), input, new PrintWriter(System.out, true));
            } catch (Exception exception) {
                exception.printStackTrace(log);
                System.out.println("Игра прервана. Подробности в wordle.log.");
            }
            if (log.checkError()) {
                System.out.println("Не удалось записать журнал wordle.log.");
            }
        } catch (IOException | SecurityException exception) {
            System.out.println("Не удалось открыть журнал wordle.log.");
        }
    }

    static void play(WordleGame game, BufferedReader input, PrintWriter output) throws IOException {
        output.println("Угадайте существительное из пяти букв за шесть попыток.");
        output.println("+ — на месте, ^ — в другом месте, - — нет совпадения.");
        output.println("Нажмите Enter, чтобы компьютер сделал ход за вас.");
        while (!game.isFinished()) {
            output.printf("Осталось попыток: %d. Введите слово.%n", game.remainingAttempts());
            String line = input.readLine();
            if (line == null) {
                output.println("Ввод завершён.");
                break;
            }
            try {
                String word = line.isBlank() ? game.hint() : WordleDictionary.normalize(line);
                String feedback = game.guess(word);
                output.println(word);
                output.println(feedback);
            } catch (InvalidWordException exception) {
                output.println(exception.getMessage());
            }
        }
        if (game.isFinished()) {
            output.println(game.isWon() ? "Вы угадали!" : "Попытки закончились.");
        }
        output.println("Загаданное слово: " + game.answer());
    }
}
