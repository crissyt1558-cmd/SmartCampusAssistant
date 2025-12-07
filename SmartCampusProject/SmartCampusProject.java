import java.util.Scanner;

public class SmartCampusProject {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Smart Campus Assistant =====");
            System.out.println("1. Student Module");
            System.out.println("2. Course / Faculty Module");
            System.out.println("3. Library Module");
            System.out.println("4. Utility Tools");
            System.out.println("5. About / Help");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String choice = input.nextLine();

            if (choice.equals("1")) {
                StudentModule.studentMenu();
            } else if (choice.equals("2")) {
                CourseModule.run(input);
            } else if (choice.equals("3")) {
                LibraryModule.run();
            } else if (choice.equals("4")) {
                UtilityTools.run();
            } else if (choice.equals("5")) {
                showHelp();
            } else if (choice.equals("6")) {
                System.out.println("Goodbye!");
                input.close();
                return;
            } else {
                System.out.println("Invalid option. Try again.");
            }
        }

    }

    private static void showHelp() {
        System.out.println("\n--- About / Help ---");
        System.out.println("Smart Campus Assistant helps manage:");
        System.out.println("- Student records");
        System.out.println("- Courses and faculty");
        System.out.println("- Library books (add/search/issue/return)");
        System.out.println("- Utility tools (like calculator or events)");
        System.out.println("Use the menu options 1-4 to access each module.");
    }
}

