package com.bfhl.api.performance;

import com.bfhl.api.dto.BfhlRequest;
import com.bfhl.api.dto.BfhlResponse;
import com.bfhl.api.service.BfhlService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bonus requirement: "Support arrays with up to 100,000 elements efficiently."
 * This is a smoke test, not a strict benchmark — it asserts the service completes
 * well within a generous time budget and produces a result of the expected shape,
 * rather than asserting an exact millisecond figure (which would be environment-dependent
 * and flaky on shared CI hardware).
 */
class BfhlServiceScaleTest {

    @Test
    @DisplayName("Processing 100,000 mixed elements completes within a generous time budget")
    void processData_handlesOneHundredThousandElements() {
        BfhlService service = new BfhlService();

        List<Object> data = new ArrayList<>(100_000);
        for (int i = 0; i < 100_000; i++) {
            switch (i % 4) {
                case 0 -> data.add(String.valueOf(i));        // number
                case 1 -> data.add("LETTER" + (i % 26));       // alphanumeric -> letters + number
                case 2 -> data.add("$");                       // special character
                default -> data.add("WORD");                    // pure alphabetic (will dedupe heavily)
            }
        }

        BfhlRequest request = new BfhlRequest();
        request.setData(data);

        long start = System.nanoTime();
        BfhlResponse response = service.processData(request, "REQ-SCALE");
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

        assertTrue(response.isSuccess());
        assertEquals(100_000, response.getSummary().getTotalElementsReceived());
        // Generous ceiling: a single-pass O(n log n) implementation should comfortably
        // finish in well under a second on typical hardware; 5s gives ample headroom
        // for slower/shared CI runners while still catching an accidentally quadratic algorithm.
        assertTrue(elapsedMs < 5000,
                "Processing 100,000 elements took " + elapsedMs + "ms, expected < 5000ms");
    }
}
