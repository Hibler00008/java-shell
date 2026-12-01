package com.javashell.parser;

/** Thrown when an input line cannot be split into a command (for example, an unterminated quote). */
public class CommandParseException extends Exception {

    private static final long serialVersionUID = 1L;

    public CommandParseException(String message) {
        super(message);
    }
}
