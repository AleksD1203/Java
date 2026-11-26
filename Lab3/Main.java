import controller.TurnstileController;
import model.CardRegistry;
import model.Turnstile;
import view.ConsoleView;

public class Main {
    public static void main(String[] args) {
        CardRegistry registry = new CardRegistry();
        Turnstile turnstile = new Turnstile(registry, 8.0);
        ConsoleView view = new ConsoleView();
        TurnstileController controller = new TurnstileController(registry, turnstile, view);
        controller.run();
    }
}
