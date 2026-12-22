package software.ulpgc.kata2.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.OptionalDouble;

public class SummaryWriter {

    public void write(OptionalDouble averageAge, OutputStream output) throws IOException {
        if (averageAge == null) {
            throw new IllegalArgumentException("Average age must not be null");
        }
        if (output == null) {
            throw new IllegalArgumentException("OutputStream must not be null");
        }

        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8));
        if (averageAge.isEmpty()) {
            writer.write("No records found.");
        } else {
            writer.write(String.format(Locale.US, "Average age: %.2f", averageAge.getAsDouble()));
        }
        writer.newLine();
        writer.flush();
    }
}
