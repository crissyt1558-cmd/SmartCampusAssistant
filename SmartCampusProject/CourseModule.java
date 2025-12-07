import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CourseModule {
    private static final String DATA_DIR = "data";
    private static final String COURSES_CSV = DATA_DIR + File.separator + "courses.csv";

    public static void run(Scanner sc) {
        ensureDataDir();
        CourseCatalog catalog = new CourseCatalog();
        try {
            catalog.loadFromCsv(COURSES_CSV);
        } catch (IOException e) {
            System.out.println("[!] Could not load existing courses: " + e.getMessage());
        }

        int choice;
        do {
            System.out.println("\n===== Course / Faculty Module =====");
            System.out.println("1. Add New Course");
            System.out.println("2. Search Course by Code");
            System.out.println("3. Search Courses by Instructor");
            System.out.println("4. Display All Courses");
            System.out.println("5. Save");
            System.out.println("6. Back to Main Menu");
            System.out.print("Select an option (1-6): ");
            choice = readInt(sc, 1, 6);

            if (choice == 1) {
                addCourseFlow(sc, catalog);
            } else if (choice == 2) {
                searchByCodeFlow(sc, catalog);
            } else if (choice == 3) {
                searchByInstructorFlow(sc, catalog);
            } else if (choice == 4) {
                displayAllFlow(catalog);
            } else if (choice == 5) {
                try {
                    catalog.saveToCsv(COURSES_CSV);
                    System.out.println("[✓] Courses saved to " + COURSES_CSV);
                } catch (IOException e) {
                    System.out.println("[!] Save failed: " + e.getMessage());
                }
            } else if (choice == 6) {
                try {
                    catalog.saveToCsv(COURSES_CSV);
                } catch (IOException ignored) {}
                System.out.println("Returning to Main Menu...");
            }
        } while (choice != 6);
    }

    private static void addCourseFlow(Scanner sc, CourseCatalog catalog) {
        System.out.println("\n-- Add New Course --");
        String code = promptNonEmpty(sc, "Course code (e.g., IT106): ")
                .toUpperCase(Locale.ROOT)
                .replaceAll("\\s+", "");
        if (!code.matches("[A-Z]{2,4}\\d{3}[A-Z]?$")) {
            System.out.println("[!] Tip: use a code like IT106 or MATH125. Proceeding anyway.");
        }
        String title = promptNonEmpty(sc, "Course title: ");
        String instructor = promptNonEmpty(sc, "Instructor name: ");
        int credits = promptInt(sc, "Credits (0-6): ", 0, 6);
        int capacity = promptInt(sc, "Capacity (1-500): ", 1, 500);

        Course c = new Course(code, title, instructor, credits, capacity);
        try {
            catalog.addCourse(c);
            System.out.println("[✓] Added: " + code + " — " + title);
        } catch (IllegalArgumentException dup) {
            System.out.println("[!] A course with code '" + code + "' already exists.");
        }
    }

    private static void searchByCodeFlow(Scanner sc, CourseCatalog catalog) {
        System.out.println("\n-- Search by Code --");
        String code = promptNonEmpty(sc, "Enter course code: ")
                .toUpperCase(Locale.ROOT)
                .replaceAll("\\s+", "");
        Optional<Course> found = catalog.findByCode(code);
        if (found.isPresent()) {
            List<Course> one = new ArrayList<Course>();
            one.add(found.get());
            printTable(one);
        } else {
            System.out.println("No match for code: " + code);
        }
    }

    private static void searchByInstructorFlow(Scanner sc, CourseCatalog catalog) {
        System.out.println("\n-- Search by Instructor --");
        String q = promptNonEmpty(sc, "Instructor contains: ");
        List<Course> matches = catalog.searchByInstructor(q);
        if (matches.isEmpty()) {
            System.out.println("No courses found for instructor containing: '" + q + "'.");
        } else {
            printTable(matches);
        }
    }

    private static void displayAllFlow(CourseCatalog catalog) {
        System.out.println("\n-- All Courses --");
        List<Course> all = catalog.getAll();
        if (all.isEmpty()) {
            System.out.println("No courses in catalog yet.");
            return;
        }
        printTable(all);
    }

    private static int readInt(Scanner sc, int min, int max) {
        while (true) {
            String line = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) throw new NumberFormatException();
                return v;
            } catch (NumberFormatException e) {
                System.out.print("Enter a number between " + min + " and " + max + ": ");
            }
        }
    }

    private static String promptNonEmpty(Scanner sc, String label) {
        System.out.print(label);
        while (true) {
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.print("Please enter a value: ");
        }
    }

    private static int promptInt(Scanner sc, String label, int min, int max) {
        System.out.print(label);
        while (true) {
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) throw new NumberFormatException();
                return v;
            } catch (NumberFormatException e) {
                System.out.print("Enter an integer between " + min + " and " + max + ": ");
            }
        }
    }

    private static void printTable(List<Course> rows) {
        List<Course> list = new ArrayList<Course>(rows);
        Collections.sort(list, new Comparator<Course>() {
            @Override public int compare(Course a, Course b) { return a.code().compareTo(b.code()); }
        });

        int wCode = Math.max(4, maxLen(list, new FieldGetter() { public String get(Course c){ return c.code(); }}));
        int wTitle = Math.max(5, maxLen(list, new FieldGetter() { public String get(Course c){ return c.title(); }}));
        int wInstr = Math.max(9, maxLen(list, new FieldGetter() { public String get(Course c){ return c.instructor(); }}));

        String header = String.format("%-" + wCode + "s  %-" + wTitle + "s  %-" + wInstr + "s  %7s  %8s",
                "CODE", "TITLE", "INSTRUCTOR", "CREDITS", "CAPACITY");
        String bar = repeat('-', header.length());
        System.out.println(bar);
        System.out.println(header);
        System.out.println(bar);
        for (Course c : list) {
            System.out.printf("%-" + wCode + "s  %-" + wTitle + "s  %-" + wInstr + "s  %7d  %8d%n",
                    c.code(), c.title(), c.instructor(), c.credits(), c.capacity());
        }
        System.out.println(bar);
    }

    private static String repeat(char ch, int n) {
        char[] arr = new char[n];
        Arrays.fill(arr, ch);
        return new String(arr);
    }

    private interface FieldGetter { String get(Course c); }

    private static int maxLen(List<Course> list, FieldGetter f) {
        int m = 0;
        for (Course c : list) {
            m = Math.max(m, f.get(c).length());
        }
        return m;
    }

    private static void ensureDataDir() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException ignored) {}
    }
}

class Course {
    private final String code;
    private final String title;
    private final String instructor;
    private final int credits;
    private final int capacity;

    public Course(String code, String title, String instructor, int credits, int capacity) {
        this.code = code == null ? "" : code.trim();
        this.title = title == null ? "" : title.trim();
        this.instructor = instructor == null ? "" : instructor.trim();
        this.credits = credits;
        this.capacity = capacity;
        if (this.code.isEmpty() || this.title.isEmpty() || this.instructor.isEmpty()) {
            throw new IllegalArgumentException("Code, title, instructor must be non-empty.");
        }
        if (credits < 0 || credits > 6) {
            throw new IllegalArgumentException("Credits must be between 0 and 6.");
        }
        if (capacity < 1 || capacity > 500) {
            throw new IllegalArgumentException("Capacity must be between 1 and 500.");
        }
    }

    public String code() { return code; }
    public String title() { return title; }
    public String instructor() { return instructor; }
    public int credits() { return credits; }
    public int capacity() { return capacity; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course c = (Course) o;
        return code.equalsIgnoreCase(c.code);
    }

    @Override public int hashCode() {
        return code.toUpperCase(Locale.ROOT).hashCode();
    }
}

class CourseCatalog {
    private final Map<String, Course> byCode = new HashMap<String, Course>();

    public void addCourse(Course c) {
        String key = c.code().toUpperCase(Locale.ROOT);
        if (byCode.containsKey(key)) {
            throw new IllegalArgumentException("Duplicate course code: " + c.code());
        }
        byCode.put(key, c);
    }

    public Optional<Course> findByCode(String code) {
        if (code == null) return Optional.empty();
        Course c = byCode.get(code.toUpperCase(Locale.ROOT));
        return Optional.ofNullable(c);
    }

    public List<Course> searchByInstructor(String query) {
        if (query == null || query.trim().isEmpty()) return Collections.emptyList();
        final String q = query.toLowerCase(Locale.ROOT);
        List<Course> out = new ArrayList<Course>();
        for (Course c : byCode.values()) {
            if (c.instructor().toLowerCase(Locale.ROOT).contains(q)) {
                out.add(c);
            }
        }
        Collections.sort(out, new Comparator<Course>() {
            @Override public int compare(Course a, Course b) { return a.code().compareTo(b.code()); }
        });
        return out;
    }

    public List<Course> getAll() {
        List<Course> list = new ArrayList<Course>(byCode.values());
        Collections.sort(list, new Comparator<Course>() {
            @Override public int compare(Course a, Course b) { return a.code().compareTo(b.code()); }
        });
        return Collections.unmodifiableList(list);
    }

    public void loadFromCsv(String path) throws IOException {
        Path p = Paths.get(path);
        if (!Files.exists(p)) {
            Files.createDirectories(p.getParent());
            List<String> header = Collections.singletonList(csvHeader());
            Files.write(p, header, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return;
        }
        BufferedReader br = Files.newBufferedReader(p);
        try {
            String line;
            boolean first = true;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (first) {
                    first = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = parseCsvLine(line, 5);
                if (parts == null) {
                    System.out.println("[!] Skipping malformed line " + lineNo + ": " + line);
                    continue;
                }
                String code = parts[0];
                String title = parts[1];
                String instructor = parts[2];
                int credits = safeParseInt(parts[3], 0);
                int capacity = safeParseInt(parts[4], 30);
                try {
                    addCourse(new Course(code, title, instructor, credits, capacity));
                } catch (IllegalArgumentException dup) {
                    System.out.println("[!] Duplicate in file ignored: " + code);
                }
            }
        } finally {
            br.close();
        }
    }

    public void saveToCsv(String path) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add(csvHeader());
        for (Course c : getAll()) {
            lines.add(toCsv(c));
        }
        Path p = Paths.get(path);
        Files.createDirectories(p.getParent());
        Files.write(p, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static String csvHeader() {
        return "code,title,instructor,credits,capacity";
    }

    private static String toCsv(Course c) {
        return joinWithComma(
                csvEscape(c.code()),
                csvEscape(c.title()),
                csvEscape(c.instructor()),
                Integer.toString(c.credits()),
                Integer.toString(c.capacity())
        );
    }

    private static String joinWithComma(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(parts[i]);
        }
        return sb.toString();
    }

    private static String csvEscape(String s) {
        if (s.indexOf(',') >= 0 || s.indexOf('"') >= 0 || s.indexOf('\n') >= 0) {
            return '"' + s.replace("\"", "\"\"") + '"';
        }
        return s;
    }

    private static String[] parseCsvLine(String line, int expected) {
        List<String> out = new ArrayList<String>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(ch);
                }
            } else {
                if (ch == ',') {
                    out.add(sb.toString());
                    sb.setLength(0);
                } else if (ch == '"') {
                    inQuotes = true;
                } else {
                    sb.append(ch);
                }
            }
        }
        out.add(sb.toString());
        if (out.size() != expected) return null;
        return out.toArray(new String[0]);
    }

    private static int safeParseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
}
