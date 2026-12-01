package com.javashell.parser;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits an input line into tokens.
 *
 * <p>Supported syntax (deliberately small):
 * <ul>
 *   <li>whitespace separates tokens;</li>
 *   <li>single quotes keep everything inside literally;</li>
 *   <li>double quotes keep spaces; inside them {@code \"} and {@code \\} are escapes;</li>
 *   <li>outside quotes a backslash escapes the next character.</li>
 * </ul>
 */
public final class CommandParser {

    private static final char NO_QUOTE = '\0';

    public ParsedCommand parse(String line) throws CommandParseException {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inToken = false; // lets an empty pair of quotes ("") still produce an empty token
        char quote = NO_QUOTE;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (quote == '\'') {
                if (c == '\'') {
                    quote = NO_QUOTE;
                } else {
                    current.append(c);
                }
            } else if (quote == '"') {
                if (c == '"') {
                    quote = NO_QUOTE;
                } else if (c == '\\' && i + 1 < line.length() && isEscapableInDoubleQuotes(line.charAt(i + 1))) {
                    current.append(line.charAt(++i));
                } else {
                    current.append(c);
                }
            } else if (c == '\'' || c == '"') {
                quote = c;
                inToken = true;
            } else if (c == '\\' && i + 1 < line.length()) {
                current.append(line.charAt(++i));
                inToken = true;
            } else if (Character.isWhitespace(c)) {
                if (inToken) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    inToken = false;
                }
            } else {
                current.append(c);
                inToken = true;
            }
        }

        if (quote != NO_QUOTE) {
            throw new CommandParseException("unterminated quoted string");
        }
        if (inToken) {
            tokens.add(current.toString());
        }
        if (tokens.isEmpty()) {
            throw new CommandParseException("empty command");
        }
        return new ParsedCommand(tokens.get(0), tokens.subList(1, tokens.size()));
    }

    private static boolean isEscapableInDoubleQuotes(char c) {
        return c == '"' || c == '\\';
    }
}
