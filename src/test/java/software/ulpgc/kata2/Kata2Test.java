package software.ulpgc.kata2;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.kata2.control.AverageAgeCalculator;
import software.ulpgc.kata2.io.CsvPersonLoader;
import software.ulpgc.kata2.io.PersonLoader;
import software.ulpgc.kata2.model.Person;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Kata2Test {

    private static final String DATASET_PATH = "src/main/resources/data-kata2.csv";

    private final PersonLoader loader = new CsvPersonLoader();
    private final AverageAgeCalculator calculator = new AverageAgeCalculator();

    @Test
    void loadsAndCalculatesAverageAgeFromFile() throws IOException {
        List<Person> people;
        try (InputStream input = Main.openFile(DATASET_PATH)) {
            people = loader.load(input);
        }

        assertEquals(15, people.size());
        OptionalDouble average = calculator.calculate(people);
        assertTrue(average.isPresent());
        assertEquals(514.0 / 15.0, average.getAsDouble(), 0.0001);
    }

    @Test
    void loadsFromUrlAndMatchesFileSummary() throws IOException {
        byte[] csvBytes = Files.readAllBytes(Path.of(DATASET_PATH));
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/data.csv", exchange -> {
            exchange.sendResponseHeaders(200, csvBytes.length);
            exchange.getResponseBody().write(csvBytes);
            exchange.close();
        });
        server.start();

        try {
            String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/data.csv";
            ByteArrayOutputStream fileOutput = new ByteArrayOutputStream();
            ByteArrayOutputStream urlOutput = new ByteArrayOutputStream();

            try (InputStream fileIn = Main.openFile(DATASET_PATH);
                 InputStream urlIn = Main.openUrl(url)) {
                Main.process(fileIn, fileOutput);
                Main.process(urlIn, urlOutput);
            }

            assertEquals(
                    fileOutput.toString(StandardCharsets.UTF_8),
                    urlOutput.toString(StandardCharsets.UTF_8)
            );
        } finally {
            server.stop(0);
        }
    }

    @Test
    void writesSummaryToConsoleAndFile(@TempDir Path tempDir) throws IOException {
        Path outputFile = tempDir.resolve("summary.txt");

        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedConsole = new ByteArrayOutputStream();
        try (InputStream input = Main.openFile(DATASET_PATH)) {
            System.setOut(new PrintStream(capturedConsole, true, StandardCharsets.UTF_8));
            Main.process(input, System.out);
        } finally {
            System.setOut(originalOut);
        }

        try (InputStream input = Main.openFile(DATASET_PATH);
             OutputStream fileOut = new FileOutputStream(outputFile.toFile())) {
            Main.process(input, fileOut);
        }

        String consoleText = capturedConsole.toString(StandardCharsets.UTF_8);
        String fileText = Files.readString(outputFile, StandardCharsets.UTF_8);

        assertEquals(fileText, consoleText);
        assertEquals("Average age: 34.27" + System.lineSeparator(), fileText);
    }

    @Test
    void throwsClearErrorForMissingFileOrInvalidUrl() {
        IOException fileEx = assertThrows(IOException.class,
                () -> Main.openFile("non-existent-file.csv"));
        assertTrue(fileEx.getMessage().contains("File not found"));

        IOException urlEx = assertThrows(IOException.class,
                () -> Main.openUrl("not-a-valid-url"));
        assertTrue(urlEx.getMessage().contains("Invalid URL"));

        IOException schemeEx = assertThrows(IOException.class,
                () -> Main.openUrl("invalidscheme://host/file.csv"));
        assertTrue(schemeEx.getMessage().contains("Invalid URL"));
    }

    @Test
    void handlesEmptyFileGracefully() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        Main.process(new ByteArrayInputStream(new byte[0]), output);

        assertEquals("No records found." + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void throwsClearErrorForMalformedRow() {
        String badColumnsCsv = """
                id;name;age;city;education
                1;Elena Morales;29
                """;
        IllegalArgumentException colEx = assertThrows(IllegalArgumentException.class, () ->
                loader.load(new ByteArrayInputStream(badColumnsCsv.getBytes(StandardCharsets.UTF_8))));
        assertTrue(colEx.getMessage().contains("Line 2"));

        String badAgeCsv = """
                id;name;age;city;education
                1;Elena Morales;veintinueve;Madrid;engineering
                """;
        IllegalArgumentException ageEx = assertThrows(IllegalArgumentException.class, () ->
                loader.load(new ByteArrayInputStream(badAgeCsv.getBytes(StandardCharsets.UTF_8))));
        assertTrue(ageEx.getMessage().contains("Line 2"));
    }

    @Test
    void producesSameSummaryRegardlessOfRowOrderOrInputOrigin() throws IOException {
        List<String> lines = Files.readAllLines(Path.of(DATASET_PATH), StandardCharsets.UTF_8);
        String header = lines.getFirst();
        List<String> dataRows = new ArrayList<>(lines.subList(1, lines.size()));
        Collections.reverse(dataRows);

        StringBuilder reordered = new StringBuilder(header).append('\n');
        for (String row : dataRows) {
            reordered.append(row).append('\n');
        }

        ByteArrayOutputStream originalOut = new ByteArrayOutputStream();
        ByteArrayOutputStream reorderedOut = new ByteArrayOutputStream();

        try (InputStream fileIn = Main.openFile(DATASET_PATH)) {
            Main.process(fileIn, originalOut);
        }
        Main.process(new ByteArrayInputStream(reordered.toString().getBytes(StandardCharsets.UTF_8)), reorderedOut);

        assertEquals(
                originalOut.toString(StandardCharsets.UTF_8),
                reorderedOut.toString(StandardCharsets.UTF_8)
        );
    }
}
