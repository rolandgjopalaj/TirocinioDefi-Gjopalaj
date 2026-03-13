package tirocinio;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class DataBase {
    private final String file_path;

    public DataBase() {
        file_path = "C:/Users/skull/Documents/JavaProjects/DataBase/users_temp.json";
    }

    public List<User> readUsers() throws IOException {
        ObjectMapper mapper  = new ObjectMapper();
        return mapper.readValue(Paths.get(file_path).toFile(), new TypeReference<List<User>>() {});
    }

    public synchronized void writeUsers(List<User> users) throws IOException {
        ObjectMapper mapper  = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        ObjectWriter writer = mapper.writerWithDefaultPrettyPrinter();
        writer.writeValue(Paths.get(file_path).toFile(), users);
    }
}
