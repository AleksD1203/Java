import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Random random = new Random();
    private static final RedBlackTree tree = new RedBlackTree();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1 -> handleRandomFill();
                case 2 -> handleSortedFill();
                case 3 -> handleInsert();
                case 4 -> handleDelete();
                case 5 -> printTreeState();
                case 6 -> {
                    tree.clear();
                    System.out.println("Tree cleared.");
                }
                case 0 -> running = false;
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Lab 6: Red-Black Tree ===");
        System.out.println("1. Fill with random numbers");
        System.out.println("2. Fill with sorted numbers (ascending)");
        System.out.println("3. Insert element");
        System.out.println("4. Delete element");
        System.out.println("5. Display tree and traversals");
        System.out.println("6. Clear tree");
        System.out.println("0. Exit");
    }

    private static void handleRandomFill() {
        int count = readPositiveInt("Enter number of elements: ");
        int[] values = generateUniqueRandomArray(count);

        tree.clear();
        for (int value : values) {
            tree.insert(value);
        }

        System.out.println("Insertion order (random): " + Arrays.toString(values));
        printTreeState();
    }

    private static void handleSortedFill() {
        int count = readPositiveInt("Enter number of elements: ");
        int[] values = generateUniqueRandomArray(count);
        Arrays.sort(values);

        tree.clear();
        for (int value : values) {
            tree.insert(value);
        }

        System.out.println("Insertion order (sorted): " + Arrays.toString(values));
        printTreeState();
    }

    private static void handleInsert() {
        int value = readInt("Enter integer to insert: ");
        if (tree.insert(value)) {
            System.out.println("Inserted: " + value);
            tree.printTree();
        } else {
            System.out.println("Value " + value + " already exists in the tree.");
        }
    }

    private static void handleDelete() {
        int value = readInt("Enter integer to delete: ");
        if (tree.delete(value)) {
            System.out.println("Deleted: " + value);
            tree.printTree();
        } else {
            System.out.println("Value " + value + " not found in the tree.");
        }
    }

    private static void printTreeState() {
        System.out.println("\nTree structure (size = " + tree.size() + "):");
        tree.printTree();
        if (!tree.isEmpty()) {
            System.out.println("In-order:    " + tree.inOrder());
            System.out.println("Pre-order:   " + tree.preOrder());
            System.out.println("Level-order: " + tree.levelOrder());
        }
    }

    private static int[] generateUniqueRandomArray(int count) {
        int bound = Math.max(100, count * 5);
        Set<Integer> unique = new LinkedHashSet<>();
        while (unique.size() < count) {
            unique.add(random.nextInt(bound) + 1);
        }
        int[] result = new int[count];
        int index = 0;
        for (int value : unique) {
            result[index++] = value;
        }
        return result;
    }

    private static int readInt(String prompt) {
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

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Number must be greater than 0.");
        }
    }
}