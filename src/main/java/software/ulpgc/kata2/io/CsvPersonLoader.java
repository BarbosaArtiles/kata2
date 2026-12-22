package software.ulpgc.kata2.io;

import software.ulpgc.kata2.model.Person;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvPersonLoader implements PersonLoader {
    private static final String DELIMITER = ";";
    private static final int EXPECTED_COLUMNS = 5;

    @Override
    public List<Person> load(InputStream input) throws IOException {
        if (input == null) {
            throw new IllegalArgumentException("InputStream must not be null");
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        if (reader.readLine() == null) {
            return List.of();
        }

        List<Person> people = new ArrayList<>();
        String line;
        int lineNumber = 1;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }
            people.add(parseLine(line, lineNumber));
        }
        return List.copyOf(people);
    }

    private Person parseLine(String line, int lineNumber) {
        String[] fields = line.split(DELIMITER, -1);
        if (fields.length != EXPECTED_COLUMNS) {
            throw new IllegalArgumentException(
                    "Line " + lineNumber + ": expected " + EXPECTED_COLUMNS + " columns, found " + fields.length
            );
        }

        try {
            int id = Integer.parseInt(fields[0].trim());
            String name = fields[1].trim();
            int age = Integer.parseInt(fields[2].trim());
            String city = fields[3].trim();
            String education = fields[4].trim();
            return new Person(id, name, age, city, education);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Line " + lineNumber + ": invalid number - " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Line " + lineNumber + ": " + e.getMessage(), e);
        }
    }
}
