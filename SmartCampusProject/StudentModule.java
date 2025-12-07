import java.io.*;
import java.util.*;

public class StudentModule {

    static Scanner input = new Scanner(System.in);
    static String fileName = "students.txt";

    public static void addStudent() {
        try {
            System.out.print("Enter Student ID: ");
            String id = input.nextLine();
            System.out.print("Enter Student Name: ");
            String name = input.nextLine();
            System.out.print("Enter Student Major: ");
            String major = input.nextLine();

            FileWriter writer = new FileWriter(fileName, true);
            writer.write(id + "," + name + "," + major + "\n");
            writer.close();

            System.out.println("Student added successfully!\n");
        } catch (IOException e) {
            System.out.println("Error saving student.");
        }
    }

    public static void searchStudent() {
        System.out.print("Enter ID or Name to search: ");
        String search = input.nextLine().toLowerCase();
        boolean found = false;

        try {
            File file = new File(fileName);
            if (!file.exists()) {
                System.out.println("No student records yet.");
                return;
            }

            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                if (line.toLowerCase().contains(search)) {
                    System.out.println(line);
                    found = true;
                }
            }
            reader.close();

            if (!found) {
                System.out.println("No matching student found.");
            }
        } catch (Exception e) {
            System.out.println("Error reading file.");
        }
    }

    public static void showAllStudents() {
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                System.out.println("No student records yet.");
                return;
            }

            Scanner reader = new Scanner(file);
            System.out.println("\n--- Student List ---");
            while (reader.hasNextLine()) {
                System.out.println(reader.nextLine());
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Error showing students.");
        }
    }

    public static void gpaCalculator() {
        System.out.print("How many classes? ");
        int num = input.nextInt();
        input.nextLine(); 

        double totalPoints = 0;
        int totalCredits = 0;

        for (int i = 1; i <= num; i++) {
            System.out.print("Enter letter grade for class " + i + " (A, B+, C, etc): ");
            String grade = input.nextLine().toUpperCase();
            System.out.print("Enter credit hours: ");
            int credits = input.nextInt();
            input.nextLine();

            double points = gradeToPoints(grade);
            totalPoints += points * credits;
            totalCredits += credits;
        }

        if (totalCredits > 0) {
            double gpa = totalPoints / totalCredits;
            System.out.printf("\nYour GPA is: %.2f\n", gpa);
        } else {
            System.out.println("Invalid credit amount.");
        }
    }

    public static double gradeToPoints(String grade) {
        switch (grade) {
            case "A": return 4.0;
            case "A-": return 3.7;
            case "B+": return 3.3;
            case "B": return 3.0;
            case "B-": return 2.7;
            case "C+": return 2.3;
            case "C": return 2.0;
            case "C-": return 1.7;
            case "D+": return 1.3;
            case "D": return 1.0;
            case "F": return 0.0;
            default: return 0.0;
        }
    }

    public static void studentMenu() {
        while (true) {
            System.out.println("\n===== Student Module =====");
            System.out.println("1. Add Student");
            System.out.println("2. Search Student");
            System.out.println("3. Show All Students");
            System.out.println("4. GPA Calculator");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            String choice = input.nextLine();

            if (choice.equals("1")) {
                addStudent();
            } else if (choice.equals("2")) {
                searchStudent();
            } else if (choice.equals("3")) {
                showAllStudents();
            } else if (choice.equals("4")) {
                gpaCalculator();
            } else if (choice.equals("5")) {
                System.out.println("Going back to main menu...\n");
                break;
            } else {
                System.out.println("Invalid choice. Try again.\n");
            }
        }
    }
}
