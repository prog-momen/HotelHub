package com.hotelhub.ui;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleReader {
    private final Scanner inputScanner;

    public ConsoleReader(Scanner inputScanner) {
        this.inputScanner = inputScanner;
    }

    public String readRequiredText(String promptLabel) {
        while (true) {
            System.out.print(promptLabel);
            String enteredText = inputScanner.nextLine().trim();
            if (!enteredText.isEmpty()) {
                return enteredText;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    public String readOptionalText(String promptLabel) {
        System.out.print(promptLabel);
        return inputScanner.nextLine().trim();
    }

    public int readInt(String promptLabel) {
        while (true) {
            System.out.print(promptLabel);
            String enteredText = inputScanner.nextLine().trim();
            try {
                return Integer.parseInt(enteredText);
            } catch (NumberFormatException parseFailure) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    public boolean readYesNo(String promptLabel) {
        while (true) {
            System.out.print(promptLabel + " (y/n): ");
            String answer = inputScanner.nextLine().trim().toLowerCase();
            if ("y".equals(answer) || "yes".equals(answer)) {
                return true;
            }
            if ("n".equals(answer) || "no".equals(answer)) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }

    public LocalDate readDate(String promptLabel) {
        while (true) {
            System.out.print(promptLabel + " (YYYY-MM-DD): ");
            String enteredText = inputScanner.nextLine().trim();
            try {
                return LocalDate.parse(enteredText);
            } catch (DateTimeParseException parseFailure) {
                System.out.println("Invalid date format. Expected YYYY-MM-DD.");
            }
        }
    }

    public YearMonth readYearMonth(String promptLabel) {
        while (true) {
            System.out.print(promptLabel + " (YYYY-MM): ");
            String enteredText = inputScanner.nextLine().trim();
            try {
                return YearMonth.parse(enteredText);
            } catch (DateTimeParseException parseFailure) {
                System.out.println("Invalid month format. Expected YYYY-MM.");
            }
        }
    }
}
