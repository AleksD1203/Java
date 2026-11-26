package controller;

import model.CardRegistry;
import model.Turnstile;
import model.card.AccumulativeCard;
import model.card.CardCategory;
import model.card.TimeBasedCard;
import model.card.TravelCard;
import model.card.TripBasedCard;
import view.ConsoleView;

import java.time.LocalDate;

public class TurnstileController {
    private final CardRegistry registry;
    private final Turnstile turnstile;
    private final ConsoleView view;

    public TurnstileController(CardRegistry registry, Turnstile turnstile, ConsoleView view) {
        this.registry = registry;
        this.turnstile = turnstile;
        this.view = view;
    }

    public void run() {
        boolean running = true;
        while (running) {
            view.printMenu();
            int choice = view.readInt("Choose option: ");
            switch (choice) {
                case 1 -> handleIssueTimeBased();
                case 2 -> handleIssueTripBased();
                case 3 -> handleIssueAccumulative();
                case 4 -> handleTopUp();
                case 5 -> handlePassTurnstile();
                case 6 -> handleTestUnreadable();
                case 7 -> view.printCards(registry.getAllCards());
                case 8 -> view.printTotalStats(turnstile.getTotalAllowed(), turnstile.getTotalDenied());
                case 9 -> view.printStatsByType(turnstile.getAllowedByType(), turnstile.getDeniedByType());
                case 10 -> runDemo();
                case 0 -> running = false;
                default -> view.printError("Unknown option.");
            }
        }
    }

    private CardCategory askCategory() {
        view.printMessage("Category: 1 - PUPIL, 2 - STUDENT, 3 - REGULAR");
        while (true) {
            int choice = view.readInt("Choose category: ");
            switch (choice) {
                case 1 -> {
                    return CardCategory.PUPIL;
                }
                case 2 -> {
                    return CardCategory.STUDENT;
                }
                case 3 -> {
                    return CardCategory.REGULAR;
                }
                default -> view.printError("Invalid category.");
            }
        }
    }

    private void handleIssueTimeBased() {
        CardCategory category = askCategory();
        view.printMessage("Period: 1 - 10 DAYS, 2 - MONTH");
        TimeBasedCard.ValidityPeriod period;
        while (true) {
            int choice = view.readInt("Choose period: ");
            if (choice == 1) {
                period = TimeBasedCard.ValidityPeriod.TEN_DAYS;
                break;
            } else if (choice == 2) {
                period = TimeBasedCard.ValidityPeriod.MONTH;
                break;
            }
            view.printError("Invalid period.");
        }
        TimeBasedCard card = registry.issueTimeBasedCard(category, LocalDate.now(), period);
        view.printMessage("Issued: " + card);
    }

    private void handleIssueTripBased() {
        CardCategory category = askCategory();
        view.printMessage("Trip pack: 1 - 5 TRIPS, 2 - 10 TRIPS");
        TripBasedCard.TripPack pack;
        while (true) {
            int choice = view.readInt("Choose pack: ");
            if (choice == 1) {
                pack = TripBasedCard.TripPack.FIVE;
                break;
            } else if (choice == 2) {
                pack = TripBasedCard.TripPack.TEN;
                break;
            }
            view.printError("Invalid pack.");
        }
        TripBasedCard card = registry.issueTripBasedCard(category, pack);
        view.printMessage("Issued: " + card);
    }

    private void handleIssueAccumulative() {
        CardCategory category = askCategory();
        double balance = view.readDouble("Initial balance: ");
        try {
            AccumulativeCard card = registry.issueAccumulativeCard(category, balance);
            view.printMessage("Issued: " + card);
        } catch (IllegalArgumentException e) {
            view.printError(e.getMessage());
        }
    }

    private void handleTopUp() {
        String id = view.readString("Enter card ID: ");
        TravelCard card = registry.findById(id);
        if (card == null) {
            view.printError("Card not found.");
            return;
        }
        if (!(card instanceof AccumulativeCard accumulativeCard)) {
            view.printError("Only accumulative cards can be topped up.");
            return;
        }
        double amount = view.readDouble("Top-up amount: ");
        try {
            accumulativeCard.topUp(amount);
            view.printMessage("Updated: " + accumulativeCard);
        } catch (IllegalArgumentException e) {
            view.printError(e.getMessage());
        }
    }

    private void handlePassTurnstile() {
        String id = view.readString("Enter card ID: ");
        TravelCard card = registry.findById(id);
        if (card == null) {
            TravelCard fakeCard = new TripBasedCard(id, CardCategory.REGULAR, TripBasedCard.TripPack.FIVE);
            Turnstile.PassResult result = turnstile.checkCard(fakeCard);
            view.printPassResult(id, result);
            return;
        }
        Turnstile.PassResult result = turnstile.checkCard(card);
        view.printPassResult(card.getId(), result);
    }

    private void handleTestUnreadable() {
        String id = view.readString("Enter card ID (or leave empty for null card): ");
        if (id.isEmpty()) {
            Turnstile.PassResult result = turnstile.checkCard(null);
            view.printPassResult(null, result);
            return;
        }
        TravelCard card = registry.findById(id);
        if (card == null) {
            view.printError("Card not found.");
            return;
        }
        card.setReadable(false);
        Turnstile.PassResult result = turnstile.checkCard(card);
        view.printPassResult(card.getId(), result);
        card.setReadable(true);
    }

    private void runDemo() {
        view.printMessage("\n--- Running Demo ---");

        TimeBasedCard studentMonth = registry.issueTimeBasedCard(
                CardCategory.STUDENT,
                LocalDate.now(),
                TimeBasedCard.ValidityPeriod.MONTH
        );
        TimeBasedCard expiredPupil = registry.issueTimeBasedCard(
                CardCategory.PUPIL,
                LocalDate.now().minusDays(20),
                TimeBasedCard.ValidityPeriod.TEN_DAYS
        );
        TripBasedCard pupilTrips = registry.issueTripBasedCard(
                CardCategory.PUPIL,
                TripBasedCard.TripPack.FIVE
        );
        AccumulativeCard regularBalance = registry.issueAccumulativeCard(CardCategory.REGULAR, 10.0);

        try {
            registry.issueAccumulativeCard(CardCategory.STUDENT, 50.0);
        } catch (IllegalArgumentException e) {
            view.printError("Attempted student accumulative card -> " + e.getMessage());
        }

        view.printPassResult(studentMonth.getId(), turnstile.checkCard(studentMonth));
        view.printPassResult(expiredPupil.getId(), turnstile.checkCard(expiredPupil));

        for (int i = 0; i < 6; i++) {
            view.printPassResult(pupilTrips.getId(), turnstile.checkCard(pupilTrips));
        }

        view.printPassResult(regularBalance.getId(), turnstile.checkCard(regularBalance));
        view.printPassResult(regularBalance.getId(), turnstile.checkCard(regularBalance));
        regularBalance.topUp(20.0);
        view.printMessage("Topped up " + regularBalance.getId() + " -> " + regularBalance.getDetails());
        view.printPassResult(regularBalance.getId(), turnstile.checkCard(regularBalance));

        view.printPassResult(null, turnstile.checkCard(null));

        TravelCard unregistered = new TripBasedCard("FAKE-9999", CardCategory.REGULAR, TripBasedCard.TripPack.TEN);
        view.printPassResult(unregistered.getId(), turnstile.checkCard(unregistered));

        view.printCards(registry.getAllCards());
        view.printTotalStats(turnstile.getTotalAllowed(), turnstile.getTotalDenied());
        view.printStatsByType(turnstile.getAllowedByType(), turnstile.getDeniedByType());
    }
}
