package com.banking.utility;

import java.math.BigDecimal;
import java.util.Scanner;

public final class InputUtility {
//Final scanner instance to read user input from the console, it helps to avoid creating multiple scanner instances
    private static final Scanner SCANNER = new Scanner(System.in);
//private constructor to prevent instantiation of the utility class
    private InputUtility() {
    }
//Method to read a non-empty string from the user
    public static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Input cannot be empty.");
        }
    }
//Method to read an integer from the user 
    public static int readInt(String prompt) {
        while (true) {
            String line = readString(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
//Method to read an integer within a specified range from the user
    public static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }
//Method to read a long integer from the user
    public static long readLong(String prompt) {
        while (true) {
            String line = readString(prompt);
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
//Method to read a BigDecimal amount from the user
    public static BigDecimal readAmount(String prompt) {
        while (true) {
            String line = readString(prompt);
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount, e.g. 2500.50");
            }
        }
    }
}
