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
            String newestTerm=matches.get(0).term();
            matches=matches.stream().filter(c->c.term().equals(newestTerm)).toList();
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

    //Prints the commands supported by the shell
    private void help(List<String> a) {
        if(a.size()>2) throw new IllegalArgumentException("usage: help [<command>]");
        output.println("new-class <course> <term> <section> \"<description>\"");
        output.println("list-classes | select-class <course> [<term>] [<section>] | show-class");
        output.println("add-category <name> <weight>");
        output.println("add-assignment <name> <category> <points> \"<description>\"");
        output.println("add-student <username> [<student-id> <last> <first>] | quit | exit");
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
