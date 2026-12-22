package software.ulpgc.kata2;

import software.ulpgc.kata2.control.AverageAgeCalculator;
import software.ulpgc.kata2.io.CsvPersonLoader;
import software.ulpgc.kata2.io.PersonLoader;
import software.ulpgc.kata2.io.SummaryWriter;
import software.ulpgc.kata2.model.Person;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.util.List;
import java.util.OptionalDouble;

public class Main {
    private static final String DEFAULT_INPUT_FILE = "src/main/resources/data-kata2.csv";

    public static void main(String[] args) {
        try (InputStream input = openInput(args)) {
            String outputFile = findOption(args, "--output-file");
            if (outputFile != null) {
                try (OutputStream output = new FileOutputStream(outputFile)) {
                    process(input, output);
                }
            } else {
                process(input, System.out);
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Data or argument error: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
        }
    }

    public static void process(InputStream input, OutputStream output) throws IOException {
        PersonLoader loader = new CsvPersonLoader();
        AverageAgeCalculator calculator = new AverageAgeCalculator();
        SummaryWriter writer = new SummaryWriter();

        List<Person> people = loader.load(input);
        OptionalDouble averageAge = calculator.calculate(people);
        writer.write(averageAge, output);
    }

    static InputStream openFile(String path) throws IOException {
        try {
            return new FileInputStream(path);
        } catch (FileNotFoundException e) {
            throw new IOException("File not found: " + path, e);
        }
    }

    static InputStream openUrl(String url) throws IOException {
        try {
            return URI.create(url).toURL().openStream();
        } catch (IllegalArgumentException | MalformedURLException e) {
            throw new IOException("Invalid URL: " + url, e);
        }
    }

    private static InputStream openInput(String[] args) throws IOException {
        String url = findOption(args, "--input-url");
        if (url != null) {
            return openUrl(url);
        }
        String file = findOption(args, "--input-file");
        return openFile(file != null ? file : DEFAULT_INPUT_FILE);
    }

    private static String findOption(String[] args, String flag) {
        for (int i = 0; i < args.length - 1; i++) {
            if (flag.equals(args[i])) {
                return args[i + 1];
            }
        }
        return null;
    }
}
