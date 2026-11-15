import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

//Loads database credentials from config.properties
record AppConfig(String url, String user, String password) {
    //Loads and validates the required database settings
    static AppConfig load() throws IOException {
        Properties properties = new Properties();
        try (var input = new FileInputStream("config.properties")) {
            properties.load(input);
        }

        return new AppConfig(required(properties,"jdbc.url"),
                required(properties,"jdbc.user"),
                required(properties,"jdbc.password"));
    }

    //Returns a required property or reports that it is missing
    private static String required(Properties properties,String propertyName) {
        String value = properties.getProperty(propertyName);
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("missing " + propertyName + " in config.properties");
        return value;
    }
}
