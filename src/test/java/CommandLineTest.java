import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CommandLineTest {
    @Test void preservesQuotedArguments() {
        assertEquals(List.of("new-class","CS410","Fa26","1","Database Systems"),
                CommandShell.parse("new-class CS410 Fa26 1 \"Database Systems\""));
    }
    @Test void rejectsUnclosedQuote() {
        assertThrows(IllegalArgumentException.class,()->CommandShell.parse("new-class \"oops"));
    }
}
