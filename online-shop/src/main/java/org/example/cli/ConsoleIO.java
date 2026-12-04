package org.example.cli;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Function;

import org.example.model.ShopException;

/** Helper for reading input and printing to the console. */
public class ConsoleIO {

    private static final int RADIX = 10;

    private final Scanner scanner;
    private final PrintStream out;
    private boolean inputClosed;

    public ConsoleIO(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    // trims the line and turns persian digits into 0-9
    public String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        if (!scanner.hasNextLine()) {
            inputClosed = true;
            return "";
        }
        return toEnglishDigits(scanner.nextLine().trim());
    }

    // ids are not case sensitive (p1 = P1) and always start with letters,
    // so a plain number like 1 is asked again
    public String readId(String prompt) {
        while (true) {
            String id = readLine(prompt).toUpperCase(Locale.ROOT);
            if (!id.matches("\\d+")) {
                return id;
            }
            printError("Please type the full id, for example P1 or O1.");
        }
    }

    public String readOrKeep(String label, String currentValue) {
        String text = readLine(label + " [" + currentValue + "]: ");
        return text.isEmpty() ? currentValue : text;
    }

    public int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (inputClosed) {
                return 0;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                printError("Please enter a number.");
            }
        }
    }

    /** Returns null if the user just presses Enter. */
    public Long readOptionalLong(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty()) {
                return null;
            }
            try {
                return Long.parseLong(text);
            } catch (NumberFormatException e) {
                printError("Please enter a number or leave it empty.");
            }
        }
    }

    public String readRequired(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty() || inputClosed) {
                return text;
            }
            printError("This field cannot be empty.");
        }
    }

    /**
     * Asks again until parser accepts the text. The parser should throw
     * ShopException for a wrong value.
     */
    public <T> T readValid(String prompt, Function<String, T> parser) {
        while (true) {
            String text = readLine(prompt);
            try {
                return parser.apply(text);
            } catch (ShopException e) {
                if (inputClosed) {
                    throw e;
                }
                printError(e.getMessage());
            }
        }
    }

    // y or yes = true, n / no / Enter = false
    public boolean readYesNo(String prompt) {
        while (true) {
            String answer = readLine(prompt + " (y/n): ").toLowerCase(Locale.ROOT);
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no") || answer.isEmpty()) {
                return false;
            }
            printError("Please answer y or n.");
        }
    }

    // false when the input is closed (end of file)
    public boolean hasMoreInput() {
        return !inputClosed;
    }

    public void printLine(String text) {
        out.println(text);
    }

    public void printTitle(String title) {
        out.println();
        out.println("===== " + title + " =====");
    }

    public void printError(String message) {
        out.println("[!] " + message);
    }

    private static String toEnglishDigits(String text) {
        StringBuilder result = new StringBuilder(text.length());
        for (char ch : text.toCharArray()) {
            if (Character.isDigit(ch)) {
                result.append(Character.forDigit(Character.digit(ch, RADIX), RADIX));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }
}
