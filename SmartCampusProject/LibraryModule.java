import java.util.ArrayList;
import java.util.Scanner;

class Book {
    String isbn;
    String title;
    String author;
    boolean issued;
    String issuedTo;
    
    public Book(String isbn, String title, String author, boolean issued, String issuedTo) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.issued = issued;
        
        if (issuedTo == null) {
            this.issuedTo = "";
        }
        else {
            this.issuedTo = issuedTo.trim();
        }
    }
}


public class LibraryModule {
    private static Scanner scnr = new Scanner(System.in);
    private static ArrayList<Book> books = new ArrayList<Book>();

    public static void run() {
        while (true) {
            System.out.println("\n---Library Module ---");
            System.out.println("1) Add Book");
            System.out.println("2) Search Book (by ISBN or Title)");
            System.out.println("3) Issue Book");
            System.out.println("4) Return Book");
            System.out.println("5) Display available books");
            System.out.println("6) Back/Exit");
            System.out.println("Choose an option: ");

            int choice = readIntSafe();

            switch(choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    searchBook();
                    break;
                case 3:
                    issueBook();
                    break;
                case 4:
                    returnBook();
                    break;
                case 5:
                    displayAvailableBooks();
                    break;
                case 6:
                    System.out.println("Leaving Library Module...");
                    return;
                default:
                    System.out.println("Invalid option.\n");
                    break;
            }
            
        }
    }

    private static void addBook() {
        System.out.print("ISBN: ");
        String isbn = scnr.nextLine().trim();
        if (isbn.length() == 0) {
            System.out.println("ISBN cannot be empty.\n");
            return;
        }

        Book existing = findByIsbn(isbn);
        if (existing != null) {
            System.out.println("A book with this ISBN already exists.\n");
            return;
        }

        System.out.print("Title: ");
        String title = scnr.nextLine().trim();
        System.out.print("Author: ");
        String author = scnr.nextLine().trim();

        Book b = new Book(isbn, title, author, false, "");
        books.add(b);
        System.out.println("Book added.\n");
    }

    private static void searchBook() {
        System.out.print("Search by ISBN or Title: ");
        String q = scnr.nextLine().trim().toLowerCase();

        boolean found = false;
        for (Book b : books) {
            if (b.isbn.equalsIgnoreCase(q) ||
                b.title.toLowerCase().contains(q)) {
                printBookLine(b);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matches.\n");
        } else {
            System.out.println();
        }
    }

    private static void issueBook() {
        System.out.print("ISBN to issue: ");
        String isbn = scnr.nextLine().trim();
        Book b = findByIsbn(isbn);

        if (b == null) {
            System.out.println("Book not found.\n");
            return;
        }

        if (b.issued) {
            System.out.println("This book is already issued to: " + b.issuedTo + "\n");
            return;
        }

        System.out.print("Issue to (name or student ID): ");
        String borrower = scnr.nextLine().trim();
        if (borrower.length() == 0) {
            System.out.println("A Borrower is required.\n");
            return;
        }

        b.issued = true;
        b.issuedTo = borrower;
        System.out.println("Book has been issued successfully.\n");
    }

    private static void returnBook() {
        System.out.print("ISBN to return: ");
        String isbn = scnr.nextLine().trim();
        Book b = findByIsbn(isbn);

        if (b == null) {
            System.out.println("Book was not found.\n");
            return;
        }

        if (!b.issued) {
            System.out.println("This book is not currently issued.\n");
            return;
        }

        b.issued = false;
        b.issuedTo = "";
        System.out.println("The book was returned successfully.\n");
    }

    private static void displayAvailableBooks() {
        boolean any = false;
        System.out.println("\n--- Available Books ---");
        for (Book b : books) {
            if (!b.issued) {
                System.out.println("ISBN: " + b.isbn + " | Title: " + b.title + " | Author: " + b.author);
                any = true;
            }
        }
        if (!any) {
            System.out.println("No available books.");
        }
        System.out.println();
    }

     private static Book findByIsbn(String isbn) {
        for (Book b : books) {
            if (b.isbn.equalsIgnoreCase(isbn)) {
                return b;
            }
        }
        return null;
    }

    private static void printBookLine(Book b) {
        System.out.println("ISBN: " + b.isbn + " | Title: " + b.title + " | Author: " + b.author + " | Issued: " + (b.issued ? "Yes, to " + b.issuedTo : "No"));
    }

    
    private static int readIntSafe() {
        while (true) {
            String s = scnr.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.print("Please enter an integer: ");
            }
        }
    }
}
