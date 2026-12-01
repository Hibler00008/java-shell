package com.javashell.parser;

import java.util.List;
import java.util.Objects;

/**
 * A tokenized input line: the command name plus its arguments.
 *
 * @param name      first token, e.g. {@code echo}
 * @param arguments remaining tokens, already unquoted
 */
public record ParsedCommand(String name, List<String> arguments) {

    public ParsedCommand {
        Objects.requireNonNull(name, "name");
        arguments = List.copyOf(arguments);
    }
}
