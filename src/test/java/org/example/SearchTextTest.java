package org.example;

import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class SearchTextTest {

    @Test
    void searchTextClearsAfterTimeout() throws Exception {

        CountDownLatch cleared = new CountDownLatch(1);

        SwingUtilities.invokeAndWait(() -> {
            SearchText searchText = new SearchText();

            searchText.addPropertyChangeListener("text", event -> {
                if ("".equals(event.getNewValue())) {
                    cleared.countDown();
                }
            });

            searchText.setText("example");

            assertEquals("example", searchText.getText());
            assertTrue(searchText.isVisible());
        });

        assertTrue(cleared.await(10, TimeUnit.SECONDS));
    }

    @Test
    void charactersAreAppendedToSearchText() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchText search = new SearchText();

            assertFalse(search.isVisible());

            search.addChar('a');
            search.addChar('b');
            search.addChar('c');

            assertEquals("abc", search.getText());
            assertTrue(search.isVisible());
        });
    }

    @Test
    void unsuccessfulSearchChangesStyle() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchText search = new SearchText();

            search.exist(false);
            search.addChar('a');

            String style = (String)
                    search.getClientProperty("FlatLaf.style");

            assertTrue(style.contains("#F5353C"));
            assertEquals("a", search.getText());
        });
    }

    @Test
    void successfulSearchRestoresStyle() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchText search = new SearchText();

            search.exist(false);
            search.addChar('a');

            search.exist(true);
            search.addChar('b');

            String style = (String)
                    search.getClientProperty("FlatLaf.style");

            assertTrue(style.contains("#135b76"));
            assertEquals("ab", search.getText());
        });
    }

    @Test
    void resetClearsSearchText() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SearchText search = new SearchText();

            search.setText("document");
            search.reset();

            assertEquals("", search.getText());
        });
    }

}