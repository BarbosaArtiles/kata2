package software.ulpgc.kata2.io;

import software.ulpgc.kata2.model.Person;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface PersonLoader {
    List<Person> load(InputStream input) throws IOException;
}