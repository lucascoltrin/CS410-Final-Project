import java.io.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

//Reads commands and validates arguments
final class CommandShell {
    private final Gradebook gradebook;
    private final BufferedReader input;
    private final PrintWriter output;
    private Gradebook.ClassInfo selectedClass;

    //Creates a command shell connected to the gradebook
    CommandShell(Gradebook gradebook, InputStream input, PrintStream output) {
        this.gradebook=gradebook;
        this.input=new BufferedReader(new InputStreamReader(input));
        this.output=new PrintWriter(output,true);
    }

    //Runs the interactive command loop until exit
    void run() throws IOException {
        output.println("Gradebook Manager. Type help for commands.");
        while (true) {
            output.print("gradebook> "); output.flush();
            String line=input.readLine(); if (line==null) { output.println(); return; }
            try { if (!execute(parse(line))) return; }
            catch (IllegalArgumentException e) { output.println("error: " + e.getMessage()); }
            catch (SQLException e) { output.println("error: " + friendlySqlMessage(e)); }
        }
    }

    //Allows whitespace inside of quoted arguments
    static List<String> parse(String line) {
        List<String> words=new ArrayList<>();
        StringBuilder word=new StringBuilder();
        boolean quoted=false;
        boolean started=false;
        for(int i=0;i<line.length();i++) {
            char c=line.charAt(i);
            if(c=='"') { quoted=!quoted; started=true; }
            else if(Character.isWhitespace(c)&&!quoted) {
                if(started) { words.add(word.toString()); word.setLength(0); started=false; }
            } else { word.append(c); started=true; }
        }
        if(quoted) throw new IllegalArgumentException("unclosed quote");
        if(started) words.add(word.toString());
        return words;
    }

    //Dispatches one parsed command and returns false when the shell should stop
    private boolean execute(List<String> args) throws SQLException {
        if (args.isEmpty()) return true;
        String command=args.get(0).toLowerCase();
        switch (command) {
            case "quit", "exit" -> { requireCount(args,1,"quit"); return false; }
            case "help" -> help(args);
            case "new-class" -> newClass(args);
            case "list-classes" -> listClasses(args);
            case "select-class" -> selectClass(args);
            case "show-class" -> showClass(args);
            case "add-category" -> addCategory(args);
            case "add-assignment" -> addAssignment(args);
            case "add-student" -> addStudent(args);
            case "show-categories", "show-assignments", "show-students", "gradebook" -> showReport(command, args);
            case "grade" -> grade(args);
            case "student-grades" -> studentGrades(args);
            default -> throw new IllegalArgumentException("unknown command '"+args.get(0)+"'; type help");
        }
        return true;
    }

    //Validates and executes the new-class command
    private void newClass(List<String> a) throws SQLException {
        requireCount(a,5,"new-class <course> <term> <section> \"<description>\"");
        int section=integer(a.get(3),"section");
        gradebook.createClass(a.get(1),a.get(2),section,a.get(4));
        output.printf("created class %s %s section %d%n",a.get(1),a.get(2),section);
    }

    //Lists every class and its current enrollment count
    private void listClasses(List<String> a) throws SQLException {
        requireCount(a,1,"list-classes"); List<Gradebook.ClassInfo> rows=gradebook.listClasses();
        output.printf("%-10s %-8s %-8s %-30s %8s%n","COURSE","TERM","SECTION","DESCRIPTION","STUDENTS");
        for (var c:rows) printClass(c); if(rows.isEmpty()) output.println("(no classes)");
    }

    //Selects the class used by later class-specific commands
    private void selectClass(List<String> a) throws SQLException {
        if(a.size()<2 || a.size()>4) throw new IllegalArgumentException("usage: select-class <course> [<term>] [<section>]");
        String term=a.size()>2?a.get(2):null;
        Integer section=a.size()>3?integer(a.get(3),"section"):null;
        List<Gradebook.ClassInfo> matches=gradebook.findClasses(a.get(1),term,section);
        if(matches.isEmpty()) throw new IllegalArgumentException("no matching class");
        if(term==null) {
            int newestTerm = matches.stream().mapToInt(c -> termOrder(c.term())).max().orElseThrow();
            matches = matches.stream().filter(c -> termOrder(c.term()) == newestTerm).toList();
        }
        if(matches.size()>1) {
            output.println("error: selection is ambiguous; candidates:");
            for(var c:matches) output.printf("  %s %s section %s%n",c.course(),c.term(),c.section());
            return;
        }
        selectedClass=matches.get(0); output.printf("selected %s %s section %s%n",selectedClass.course(),selectedClass.term(),selectedClass.section());
    }

    //Displays the selected class and its current enrollment count
    private void showClass(List<String> a) throws SQLException {
        requireCount(a,1,"show-class"); Gradebook.ClassInfo c=gradebook.getClass(requireSelected());
        if(c==null) { selectedClass=null; throw new IllegalArgumentException("selected class no longer exists"); }
        output.printf("%-10s %-8s %-8s %-30s %8s%n","COURSE","TERM","SECTION","DESCRIPTION","STUDENTS"); printClass(c);
    }

    //Adds a grading category to the selected class
    private void addCategory(List<String> a) throws SQLException {
        requireCount(a,3,"add-category <name> <weight>"); double weight=positive(a.get(2),"weight");
        gradebook.addCategory(requireSelected(),a.get(1),weight); output.printf("added category %s with weight %s%n",a.get(1),weight);
    }

    //Adds an assignment to a category in the selected class
    private void addAssignment(List<String> a) throws SQLException {
        requireCount(a,5,"add-assignment <name> <category> <points> \"<description>\""); double points=positive(a.get(3),"points");
        gradebook.addAssignment(requireSelected(),a.get(1),a.get(2),points,a.get(4));
        output.printf("added assignment %s to %s (%s points)%n",a.get(1),a.get(2),points);
    }

    //Creates or finds a student and enrolls them in the selected class
    private void addStudent(List<String> a) throws SQLException {
        Gradebook.ClassInfo selected=requireSelected();
        if(a.size()==2) { gradebook.addExistingStudent(selected,a.get(1)); output.println("enrolled student "+a.get(1)); return; }
        if(a.size()!=5) throw new IllegalArgumentException("usage: add-student <username> [<student-id> <last> <first>]");
        String warning=gradebook.addStudent(selected,a.get(1),integer(a.get(2),"student-id"),a.get(3),a.get(4));
        if(warning!=null) output.println(warning); output.println("enrolled student "+a.get(1));
    }

    //Orders common term labels such as Fa26 and FALL2026 by year and season
    private static int termOrder(String term) {
        var match = java.util.regex.Pattern.compile("(?i)(sp(?:ri(?:ng)?)?|su(?:mm(?:er)?)?|fa(?:ll)?|wi(?:nt(?:er)?)?)([0-9]{2}|[0-9]{4})").matcher(term);
        if (!match.matches()) {
            return -1;
        }
        int year = Integer.parseInt(match.group(2));
        if (match.group(2).length() == 2) {
            year += 2000;
        }
        int season = switch (match.group(1).substring(0, 2).toLowerCase(java.util.Locale.ROOT)) {
            case "sp" -> 1;
            case "su" -> 2;
            case "fa" -> 3;
            default -> 0;
        };
        return year * 4 + season;
    }

    //Displays class categories, assignments, students or grade totals
    private void showReport(String command, List<String> args) throws SQLException {
        String filter = null;
        if (command.equals("show-students")) {
            if (args.size() > 2) {
                throw new IllegalArgumentException("usage: show-students [<string>]");
            }
            filter = args.size() == 2 ? args.get(1) : "";
        } else {
            requireCount(args, 1, command);
        }
        Gradebook.ClassInfo selected = requireSelected();
        switch (command) {
            case "show-categories" -> printTable(
                    gradebook.report(Gradebook.CATEGORIES, selected, null), "CATEGORY", "WEIGHT", "PERCENT");
            case "show-students" -> printTable(
                    gradebook.report(Gradebook.STUDENTS, selected, filter), "USERNAME", "ID", "LAST", "FIRST");
            case "gradebook" -> printTable(
                    gradebook.report(Gradebook.GRADEBOOK, selected, null), "USERNAME", "ID", "LAST", "FIRST", "TOTAL", "ATTEMPTED");
            case "show-assignments" -> {
                String category = null;
                List<String[]> assignments = gradebook.report(Gradebook.ASSIGNMENTS, selected, null);
                List<String[]> group = new ArrayList<>();
                for (String[] row : assignments) {
                    if (!row[0].equals(category)) {
                        if (category != null) {
                            printTable(group, "ASSIGNMENT", "POINTS", "DESCRIPTION");
                            group.clear();
                        }
                        category = row[0];
                        output.printf("%s (%s possible points)%n", category, row[4]);
                    }
                    if (row[1] != null) {
                        group.add(new String[]{row[1], row[2], row[3]});
                    }
                }
                printTable(group, "ASSIGNMENT", "POINTS", "DESCRIPTION");
            }
        }
    }

    //Records a grade and warns when it exceeds the assignment maximum
    private void grade(List<String> args) throws SQLException {
        requireCount(args, 4, "grade <assignment> <username> <points>");
        Gradebook.ClassInfo selected = requireSelected();
        double points;
        try {
            points = Double.parseDouble(args.get(3));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("points must be a nonnegative number");
        }
        if (!Double.isFinite(points) || points < 0) {
            throw new IllegalArgumentException("points must be a nonnegative number");
        }
        double maximum = gradebook.grade(selected, args.get(1), args.get(2), points);
        output.printf("recorded %s points for %s on %s%n", args.get(3), args.get(2), args.get(1));
        if (points > maximum) {
            output.printf("warning: points exceed the assignment maximum of %s%n", maximum);
        }
    }

    //Displays assignment grades, category subtotals and both overall grades
    private void studentGrades(List<String> args) throws SQLException {
        requireCount(args, 2, "student-grades <username>");
        var rows = gradebook.report(Gradebook.STUDENT_GRADES, requireSelected(), args.get(1));
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("student is not enrolled in the selected class");
        }
        List<String[]> detail = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row[0] == null) {
                break;
            }
            if (row[2] != null) {
                detail.add(new String[]{row[0], row[2], row[4] == null ? "ungraded" : row[4], row[3], ""});
            }
            if (i + 1 == rows.size() || !row[0].equals(rows.get(i + 1)[0])) {
                detail.add(new String[]{row[0], "Subtotal (weight " + row[1] + ")", row[5], row[6], row[7]});
            }
        }
        printTable(detail, "CATEGORY", "ASSIGNMENT", "EARNED", "POSSIBLE", "ATTEMPTED");
        String[] totals = rows.get(0);
        output.printf("Total grade: %s%%%nAttempted grade: %s%n",
                totals[8], totals[9] == null ? "n/a" : totals[9] + "%");
    }

    //Prints aligned columns and replaces missing values with n/a
    private void printTable(List<String[]> rows, String... headers) {
        if (rows.isEmpty()) {
            output.println("(no rows)");
            return;
        }
        int[] widths = new int[headers.length];
        List<String[]> table = new ArrayList<>();
        table.add(headers);
        table.addAll(rows);
        for (String[] row : table) {
            for (int i = 0; i < widths.length; i++) {
                widths[i] = Math.max(widths[i], row[i] == null ? 3 : row[i].length());
            }
        }
        for (String[] row : table) {
            for (int i = 0; i < widths.length; i++) {
                output.printf("%-" + widths[i] + "s  ", row[i] == null ? "n/a" : row[i]);
            }
            output.println();
        }
    }

    //Prints command usage for one command or the entire shell
    private void help(List<String> a) {
        if(a.size()>2) throw new IllegalArgumentException("usage: help [<command>]");
        List<String> usage = List.of(
                "new-class <course> <term> <section> \"<description>\"",
                "list-classes", "select-class <course> [<term>] [<section>]", "show-class",
                "show-categories", "add-category <name> <weight>", "show-assignments",
                "add-assignment <name> <category> <points> \"<description>\"",
                "add-student <username> [<student-id> <last> <first>]",
                "show-students [<string>]", "grade <assignment> <username> <points>",
                "student-grades <username>", "gradebook", "help [<command>]", "quit", "exit");
        if (a.size() == 1) {
            usage.forEach(output::println);
            return;
        }
        String command = a.get(1);
        String entry = usage.stream().filter(line -> line.equalsIgnoreCase(command)
                || line.regionMatches(true, 0, command + " ", 0, command.length() + 1))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("unknown command '" + command + "'"));
        output.println(entry);
    }

    //Returns the selected class or reports that no class is selected
    private Gradebook.ClassInfo requireSelected() {
        if(selectedClass==null) {
            throw new IllegalArgumentException("no class selected");
        }
        return selectedClass;
    }

    //Checks that a command contains the expected number of arguments
    private static void requireCount(List<String> a,int count,String usage) {
        if(a.size()!=count) {
            throw new IllegalArgumentException("usage: "+usage);
        }
    }

    //Parses and validates a positive decimal number
    private static double positive(String raw,String label) {
        try {
            double value=Double.parseDouble(raw);
            if(!Double.isFinite(value)||value<=0) {
                throw new NumberFormatException();
            }
            return value;
        } catch(NumberFormatException e) {
            throw new IllegalArgumentException(label+" must be a positive number");
        }
    }

    //Parses and validates an integer argument
    private static int integer(String raw,String label) {
        try {
            return Integer.parseInt(raw);
        } catch(NumberFormatException e) {
            throw new IllegalArgumentException(label+" must be an integer");
        }
    }

    //Prints one class
    private void printClass(Gradebook.ClassInfo c) {
        output.printf("%-10s %-8s %-8s %-30s %8d%n",c.course(),c.term(),c.section(),c.description(),c.students());
    }

    //Converts a database exception into a readable message
    private static String friendlySqlMessage(SQLException e) {
        if(e.getErrorCode()==1062) {
            return "that value already exists";
        }
        if(e.getErrorCode()==1452) {
            return "related record does not exist";
        }
        if(e.getSQLState()!=null && e.getSQLState().startsWith("23")) {
            return "the request violates a database constraint";
        }
        return e.getMessage()==null?"database operation failed":e.getMessage().replaceAll("[\\r\\n]+"," ");
    }
}
