package view;

import model.Turnstile;
import model.card.CardType;
import model.card.TravelCard;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleView {
    private final Scanner scanner = new Scanner(System.in);

    public void printMenu() {
        System.out.println("\n=== Rapid Tram Turnstile ===");
        System.out.println("1. Issue time-based card");
        System.out.println("2. Issue trip-based card");
        System.out.println("3. Issue accumulative card");
        System.out.println("4. Top up accumulative card");
        System.out.println("5. Pass turnstile");
        System.out.println("6. Test unreadable card");
        System.out.println("7. Show all cards");
        System.out.println("8. Show total statistics");
        System.out.println("9. Show statistics by card type");
        System.out.println("10. Run demo");
        System.out.println("0. Exit");
    }

    public String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer, try again.");
            }
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    public void printMessage(String message) {
        System.out.println(message);
    }

    public void printError(String message) {
        System.out.println("Error: " + message);
    }

    public void printCards(List<TravelCard> cards) {
        if (cards.isEmpty()) {
            System.out.println("No cards issued yet.");
            return;
        }
        System.out.println("\n--- Issued Cards ---");
        for (TravelCard card : cards) {
            System.out.println(card);
        }
    }

    public void printPassResult(String cardId, Turnstile.PassResult result) {
        String label = cardId == null ? "UNKNOWN" : cardId;
        if (result == Turnstile.PassResult.ALLOWED) {
            System.out.println("PASS ALLOWED (" + label + ")");
        } else {
            System.out.println("PASS DENIED (" + label + ") - " + result);
        }
    }

    public void printTotalStats(int allowed, int denied) {
        System.out.println("\n--- Total Statistics ---");
        System.out.println("Allowed: " + allowed);
        System.out.println("Denied: " + denied);
        System.out.println("Total attempts: " + (allowed + denied));
    }

    public void printStatsByType(
            Map<CardType, Integer> allowedByType,
            Map<CardType, Integer> deniedByType
    ) {
        System.out.println("\n--- Statistics by Card Type ---");
        for (CardType type : CardType.values()) {
            int allowed = allowedByType.getOrDefault(type, 0);
            int denied = deniedByType.getOrDefault(type, 0);
            System.out.println(type + " -> Allowed: " + allowed + ", Denied: " + denied);
        }
    }
}
