package prog6112;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class PROG6112Test {
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final java.util.Scanner originalScanner = PROG6112.scanner;

    @BeforeEach
    void setUp() {
        // Redirect System.out to capture console output
        System.setOut(new PrintStream(outContent));
        // Clear the seriesList before each test
        PROG6112.seriesList = new ArrayList<>();
        // Reset Scanner input (will be set per test)
        PROG6112.scanner = new java.util.Scanner(System.in);
    }

    @AfterEach
   public  void TestTearDown() {
        // Restore original System.out and Scanner
        System.setOut(originalOut);
        PROG6112.scanner = originalScanner;
        System.setIn(System.in); // Reset input stream
        outContent.reset(); // Clear output for next test
    }

    @Test
    void testCaptureNewSeries_ValidInput() {
        String input = "S001\nSeries1\n10\n5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        PROG6112.scanner = new java.util.Scanner(System.in);

        PROG6112.captureNewSeries();

        assertEquals(1, PROG6112.seriesList.size());
        assertEquals("S001", PROG6112.seriesList.get(0).SeriesId);
        assertEquals("Series1", PROG6112.seriesList.get(0).SeriesName);
        assertEquals("10", PROG6112.seriesList.get(0).SeriesAge);
        assertEquals("5", PROG6112.seriesList.get(0).SeriesNumberOfEpisodes);
        assertTrue(outContent.toString().contains("Series processed successfully!!"));
    }

    @Test
    void testCaptureNewSeries_InvalidAge() {
        String input = "S002\nSeries2\nabc\n20\n5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        PROG6112.scanner = new java.util.Scanner(System.in);

        PROG6112.captureNewSeries();

        assertEquals(1, PROG6112.seriesList.size());
        assertEquals("S002", PROG6112.seriesList.get(0).SeriesId);
        assertEquals("Series2", PROG6112.seriesList.get(0).SeriesName);
        assertEquals("5", PROG6112.seriesList.get(0).SeriesAge); // Accepts 5 after invalid inputs
        assertEquals("", PROG6112.seriesList.get(0).SeriesNumberOfEpisodes); // No episodes due to loop exit
        assertTrue(outContent.toString().contains("You have entered an incorrect series age!!!"));
    }

    @Test
    void testSearchSeries_ExistingId() {
        PROG6112.seriesList.add(new PROG6112.SeriesModel() {{
            SeriesId = "S001";
            SeriesName = "Series1";
            SeriesAge = "10";
            SeriesNumberOfEpisodes = "5";
        }});
        String input = "S001\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        PROG6112.scanner = new java.util.Scanner(System.in);

        PROG6112.searchSeries();

        String output = outContent.toString();
        assertTrue(output.contains("SERIES ID: S001"));
        assertTrue(output.contains("SERIES NAME: Series1"));
        assertTrue(output.contains("SERIES AGE RESTRICTION: 10"));
        assertTrue(output.contains("SERIES NUMBER OF EPISODES: 5"));
    }

    @Test
    void testSearchSeries_NonExistingId() {
        String input = "S999\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        PROG6112.scanner = new java.util.Scanner(System.in);

        PROG6112.searchSeries();

        assertTrue(outContent.toString().contains("Series with Series Id: S999 was not found!"));
    }

    @Test
    void testUpdateSeriesAgeRestriction_ValidUpdate() {
        PROG6112.seriesList.add(new PROG6112.SeriesModel() {{
            SeriesId = "S001";
            SeriesName = "Series1";
            SeriesAge = "10";
            SeriesNumberOfEpisodes = "5";
        }});
        String input = "S001\n12\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        PROG6112.scanner = new java.util.Scanner(System.in);

        PROG6112.updateSeriesAgeRestriction();

        assertEquals("12", PROG6112.seriesList.get(0).SeriesAge);
        assertTrue(outContent.toString().contains("Age restriction updated successfully!"));
    }

    @Test
    void testDeleteSeries_ConfirmedDelete() {
        PROG6112.seriesList.add(new PROG6112.SeriesModel() {{
            SeriesId = "S001";
            SeriesName = "Series1";
            SeriesAge = "10";
            SeriesNumberOfEpisodes = "5";
        }});
        String input = "S001\ny\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        PROG6112.scanner = new java.util.Scanner(System.in);

        PROG6112.deleteSeries();

        assertEquals(0, PROG6112.seriesList.size());
        assertTrue(outContent.toString().contains("Series with Series Id: S001 WAS deleted!"));
    }

    @Test
    void testDeleteSeries_CancelledDelete() {
        PROG6112.seriesList.add(new PROG6112.SeriesModel() {{
            SeriesId = "S001";
            SeriesName = "Series1";
            SeriesAge = "10";
            SeriesNumberOfEpisodes = "5";
        }});
        String input = "S001\nn\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        PROG6112.scanner = new java.util.Scanner(System.in);

        PROG6112.deleteSeries();

        assertEquals(1, PROG6112.seriesList.size());
        assertTrue(outContent.toString().contains("Deletion cancelled."));
    }

    @Test
    void testPrintSeriesReport_EmptyList() {
        PROG6112.printSeriesReport();

        assertTrue(outContent.toString().contains("No series available."));
    }

    @Test
    void testPrintSeriesReport_NonEmptyList() {
        PROG6112.seriesList.add(new PROG6112.SeriesModel() {{
            SeriesId = "S001";
            SeriesName = "Series1";
            SeriesAge = "10";
            SeriesNumberOfEpisodes = "5";
        }});
        PROG6112.printSeriesReport();

        String output = outContent.toString();
        assertTrue(output.contains("SERIES REPORT - 2025"));
        assertTrue(output.contains("SERIES ID: S001"));
        assertTrue(output.contains("SERIES NAME: Series1"));
        assertTrue(output.contains("SERIES AGE RESTRICTION: 10"));
        assertTrue(output.contains("SERIES NUMBER OF EPISODES: 5"));
        assertTrue(output.contains("Generated on:"));
    }
}