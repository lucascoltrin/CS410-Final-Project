import java.sql.Connection;
import java.sql.DriverManager;

// Opens the database connection and starts the gradebook command shell.
public final class Main {
    private Main() {}
    public static void main(String[] args) {
        try {
            AppConfig config=AppConfig.load();
            try(Connection connection=DriverManager.getConnection(config.url(),config.user(),config.password())) {
                new CommandShell(new Gradebook(connection),System.in,System.out).run();
            }
        } catch(Exception e) {
            System.err.println("error: "+(e.getMessage()==null?"could not start gradebook":e.getMessage().replaceAll("[\\r\\n]+"," ")));
            System.exit(1);
        }
    }
}
