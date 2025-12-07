import java.util.ArrayList;
import java.util.Scanner;

public class UtilityTools {

    static Scanner input = new Scanner(System.in);
    static ArrayList<String> events = new ArrayList<>();

    public static void run() {
        utilityMenu();
    }

    // Main Utility
    public static void utilityMenu() {
        int choice;

        do {
            System.out.println("\n===== Utility Tools =====");
            System.out.println("1. Calculator");
            System.out.println("2. Event Scheduler");
            System.out.println("3. Return to Main Menu");
            System.out.print("Enter choice: ");
            choice = input.nextInt();

            switch (choice) {
                case 1:
                    calculator();
                    break;
                case 2:
                    eventScheduler();
                    break;
                case 3:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 3);
    }

    //  Simple Calculator
    public static void calculator() {
        System.out.println("\n--- Calculator ---");
        System.out.print("Enter first number: ");
        double num1 = input.nextDouble();

        System.out.print("Enter second number: ");
        double num2 = input.nextDouble();

        System.out.print("Select operation (+, -, *, /): ");
        char op = input.next().charAt(0);

        switch (op) {
            case '+':
                System.out.println("Result: " + (num1 + num2));
                break;
            case '-':
                System.out.println("Result: " + (num1 - num2));
                break;
            case '*':
                System.out.println("Result: " + (num1 * num2));
                break;
            case '/':
                if (num2 == 0) {
                    System.out.println("Error: cannot divide by zero.");
                } else {
                    System.out.println("Result: " + (num1 / num2));
                }
                break;
            default:
                System.out.println("Invalid operation.");
        }
    }

    //  Event Scheduler (Add / View Events)
    public static void eventScheduler() {
        int choice;
        input.nextLine(); // clear buffer

        do {
            System.out.println("\n--- Event Scheduler ---");
            System.out.println("1. Add Event");
            System.out.println("2. View Events");
            System.out.println("3. Return");
            System.out.print("Enter choice: ");
            choice = input.nextInt();
            input.nextLine(); // clear buffer

            switch (choice) {
                case 1:
                    System.out.print("Enter event name: ");
                    String event = input.nextLine();
                    events.add(event);
                    System.out.println("Event added.");
                    break;
                case 2:
                    System.out.println("\nScheduled Events:");
                    if (events.isEmpty()) {
                        System.out.println("No events scheduled.");
                    } else {
                        for (String e : events) {
                            System.out.println("- " + e);
                        }
                    }
                    break;
                case 3:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 3);
    }
}