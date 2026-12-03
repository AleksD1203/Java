import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ReflectionStringDemo {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("=== Lab 10 / Task 1: String Mutation via Reflection ===");

        String literal = "Original literal";
        String literalReplacement = "Modified literal";

        System.out.println("\n--- Case 1: String literal ---");
        System.out.println("Before: literal = \"" + literal + "\"");
        try {
            mutateString(literal, literalReplacement);
            System.out.println("After:  literal = \"" + literal + "\"");
            System.out.println("Same literal from String Pool: \"" + "Original literal" + "\"");

            System.out.println("\n--- Case 2: String from keyboard ---");
            System.out.print("Enter initial string: ");
            String userInput = scanner.nextLine();
            System.out.print("Enter replacement string: ");
            String userReplacement = scanner.nextLine();

            System.out.println("Before: userInput = \"" + userInput + "\"");
            mutateString(userInput, userReplacement);
            System.out.println("After:  userInput = \"" + userInput + "\"");
        } catch (ReflectiveOperationException | RuntimeException e) {
            System.out.println("Reflection failed: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            System.out.println("Run with: java --add-opens java.base/java.lang=ALL-UNNAMED ReflectionStringDemo");
        }
    }

    private static void mutateString(String target, String replacement) throws ReflectiveOperationException {
        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);

        Object replacementValue = valueField.get(replacement);
        if (replacementValue instanceof byte[] bytes) {
            Field coderField = String.class.getDeclaredField("coder");
            coderField.setAccessible(true);
            valueField.set(target, bytes.clone());
            coderField.setByte(target, coderField.getByte(replacement));
        } else if (replacementValue instanceof char[] chars) {
            valueField.set(target, chars.clone());
        }

        Field hashField = String.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.setInt(target, 0);

        try {
            Field hashIsZeroField = String.class.getDeclaredField("hashIsZero");
            hashIsZeroField.setAccessible(true);
            hashIsZeroField.setBoolean(target, false);
        } catch (NoSuchFieldException ignored) {
        }
    }
}