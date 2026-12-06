package ru.yandex.practicum.wordle;

class InvalidWordException extends Exception {
    InvalidWordException(String message) {
        super(message);
    }
}
