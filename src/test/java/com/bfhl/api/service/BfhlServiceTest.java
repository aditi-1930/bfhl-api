package com.bfhl.api.service;

import com.bfhl.api.dto.BfhlRequest;
import com.bfhl.api.dto.BfhlResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BfhlServiceTest {

    private BfhlService service;

    @BeforeEach
    void setUp() {
        service = new BfhlService();
    }

    // ─── sanitizeInput ───────────────────────────────────────────────────────

    @Test
    @DisplayName("sanitizeInput removes nulls, empty strings, and whitespace")
    void sanitizeInput_removesInvalidEntries() {
        List<Object> raw = Arrays.asList("A", null, "", "  ", "1");
        List<String> result = service.sanitizeInput(raw);
        assertEquals(List.of("A", "1"), result);
    }

    @Test
    @DisplayName("sanitizeInput with null list returns empty list")
    void sanitizeInput_nullList() {
        assertEquals(Collections.emptyList(), service.sanitizeInput(null));
    }

    // ─── isNumber ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("isNumber identifies integers")
    void isNumber_integer() {
        assertTrue(service.isNumber("42"));
        assertTrue(service.isNumber("-10"));
        assertTrue(service.isNumber("0"));
    }

    @Test
    @DisplayName("isNumber identifies decimals")
    void isNumber_decimal() {
        assertTrue(service.isNumber("25.5"));
        assertTrue(service.isNumber("-100.75"));
    }

    @Test
    @DisplayName("isNumber rejects non-numbers")
    void isNumber_rejectsNonNumbers() {
        assertFalse(service.isNumber("A"));
        assertFalse(service.isNumber("A1"));
        assertFalse(service.isNumber("$"));
        assertFalse(service.isNumber(""));
        assertFalse(service.isNumber(null));
    }

    // ─── isAlphabetic ────────────────────────────────────────────────────────

    @Test
    @DisplayName("isAlphabetic identifies pure letter strings")
    void isAlphabetic_pureLetters() {
        assertTrue(service.isAlphabetic("ABC"));
        assertTrue(service.isAlphabetic("xyz"));
        assertTrue(service.isAlphabetic("A"));
    }

    @Test
    @DisplayName("isAlphabetic rejects mixed or empty strings")
    void isAlphabetic_rejectsMixed() {
        assertFalse(service.isAlphabetic("A1"));
        assertFalse(service.isAlphabetic("$"));
        assertFalse(service.isAlphabetic(""));
        assertFalse(service.isAlphabetic(null));
    }

    // ─── isAlphanumeric ──────────────────────────────────────────────────────

    @Test
    @DisplayName("isAlphanumeric identifies strings with both letters and digits")
    void isAlphanumeric_mixed() {
        assertTrue(service.isAlphanumeric("A1B2"));
        assertTrue(service.isAlphanumeric("Test123"));
        assertTrue(service.isAlphanumeric("A9"));
    }

    @Test
    @DisplayName("isAlphanumeric rejects pure numbers and pure letters")
    void isAlphanumeric_rejectsPure() {
        assertFalse(service.isAlphanumeric("123"));
        assertFalse(service.isAlphanumeric("ABC"));
        assertFalse(service.isAlphanumeric("A1$"));
        assertFalse(service.isAlphanumeric(""));
        assertFalse(service.isAlphanumeric(null));
    }

    // ─── isSpecialCharacter ──────────────────────────────────────────────────

    @Test
    @DisplayName("isSpecialCharacter identifies special character strings")
    void isSpecialCharacter_special() {
        assertTrue(service.isSpecialCharacter("$"));
        assertTrue(service.isSpecialCharacter("@"));
        assertTrue(service.isSpecialCharacter("#"));
    }

    @Test
    @DisplayName("isSpecialCharacter rejects letters/digits")
    void isSpecialCharacter_rejects() {
        assertFalse(service.isSpecialCharacter("A"));
        assertFalse(service.isSpecialCharacter("1"));
        assertFalse(service.isSpecialCharacter(""));
        assertFalse(service.isSpecialCharacter(null));
    }

    // ─── processData: Example 1 ──────────────────────────────────────────────

    @Test
    @DisplayName("Example 1: A, 1, 22, $, B, 7")
    void processData_example1() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("A", "1", "22", "$", "B", "7"));

        BfhlResponse res = service.processData(req, "REQ-1001");

        assertTrue(res.isSuccess());
        assertEquals("REQ-1001", res.getRequestId());
        assertTrue(res.getOddNumbers().containsAll(List.of("1", "7")));
        assertTrue(res.getEvenNumbers().contains("22"));
        assertTrue(res.getAlphabets().containsAll(List.of("A", "B")));
        assertTrue(res.getSpecialCharacters().contains("$"));
        assertEquals("30", res.getSum());
        assertEquals("22", res.getLargestNumber());
        assertEquals("1", res.getSmallestNumber());
        assertEquals(2, res.getAlphabetCount());
        assertEquals(3, res.getNumberCount());
        assertEquals(1, res.getSpecialCharacterCount());
        assertFalse(res.isContainsDuplicates());
        assertEquals(15, res.getProcessingTimeMs() >= 0 ? 15 : -1, 15); // just positive
        assertTrue(res.getProcessingTimeMs() >= 0);
    }

    // ─── processData: Example 3 (duplicates) ─────────────────────────────────

    @Test
    @DisplayName("Example 3: handles duplicates and nulls")
    void processData_example3_duplicatesAndNulls() {
        BfhlRequest req = new BfhlRequest();
        req.setData(Arrays.asList("10", "10", "A", "A", "", null, "&", "5"));

        BfhlResponse res = service.processData(req, "REQ-1003");

        assertTrue(res.isSuccess());
        assertTrue(res.isContainsDuplicates());
        assertNotNull(res.getUniqueElementCount());
        assertEquals(4, res.getUniqueElementCount());
        assertTrue(res.getOddNumbers().contains("5"));
        assertTrue(res.getEvenNumbers().contains("10"));
        assertEquals("A", res.getAlphabets().get(0));
        assertEquals("15", res.getSum());
        // summary checks
        assertEquals(8, res.getSummary().getTotalElementsReceived());
        assertEquals(6, res.getSummary().getValidElementsProcessed());
        assertEquals(2, res.getSummary().getInvalidElementsIgnored());
    }

    // ─── processData: Example 4 (negatives and decimals) ─────────────────────

    @Test
    @DisplayName("Example 4: negative and decimal numbers")
    void processData_example4_negativesAndDecimals() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("-10", "25.5", "-100.75", "B", "@", "5", "A9"));

        BfhlResponse res = service.processData(req, "REQ-1004");

        assertTrue(res.isSuccess());
        // -10 + 25.5 + (-100.75) + 5 + 9 (digit extracted from "A9") = -71.25
        assertEquals("-71.25", res.getSum());
        assertEquals("25.5", res.getLargestNumber());
        assertEquals("-100.75", res.getSmallestNumber());
        assertFalse(res.isContainsDuplicates());
    }

    // ─── processData: alphanumeric splitting ─────────────────────────────────

    @Test
    @DisplayName("Alphanumeric strings are correctly split into letters and numbers")
    void processData_alphanumericSplitting() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("A1B2"));

        BfhlResponse res = service.processData(req, "REQ-TEST");

        // "A1B2": the digits 1 and 2 are not adjacent (separated by "B"),
        // so they form two separate digit runs -> two numbers (1 and 2),
        // plus letters A and B extracted individually.
        assertEquals(2, res.getNumberCount());
        assertEquals(2, res.getAlphabetCount());
        assertTrue(res.getAlphabets().contains("A"));
        assertTrue(res.getAlphabets().contains("B"));
        assertTrue(res.getSortedNumbers().containsAll(List.of("1", "2")));
    }

    // ─── processData: vowel counting ─────────────────────────────────────────

    @Test
    @DisplayName("Vowel count is correctly calculated")
    void processData_vowelCount() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("AEI", "B", "1"));

        BfhlResponse res = service.processData(req, "REQ-VOWEL");

        assertNotNull(res.getVowelCount());
        assertEquals(3, res.getVowelCount()); // A, E, I
    }

    // ─── processData: empty data ─────────────────────────────────────────────

    @Test
    @DisplayName("Empty data list returns zeroed counts")
    void processData_emptyData() {
        BfhlRequest req = new BfhlRequest();
        req.setData(Collections.emptyList());

        BfhlResponse res = service.processData(req, "REQ-EMPTY");

        assertTrue(res.isSuccess());
        assertEquals(0, res.getNumberCount());
        assertEquals(0, res.getAlphabetCount());
        assertEquals(0, res.getSpecialCharacterCount());
        assertEquals("0", res.getSum());
    }

    // ─── processData: alphabet frequency ─────────────────────────────────────

    @Test
    @DisplayName("Alphabet frequency map is correctly populated")
    void processData_alphabetFrequency() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("AA", "B"));

        BfhlResponse res = service.processData(req, "REQ-FREQ");

        assertNotNull(res.getAlphabetFrequency());
        assertEquals(2, res.getAlphabetFrequency().get("A"));
        assertEquals(1, res.getAlphabetFrequency().get("B"));
    }

    // ─── processData: longest and shortest alpha ──────────────────────────────

    @Test
    @DisplayName("Longest and shortest alphabetical strings are identified")
    void processData_longestShortestAlpha() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("ABC", "Z", "Test", "1"));

        BfhlResponse res = service.processData(req, "REQ-LS");

        assertEquals("TEST", res.getLongestAlphabeticValue());
        assertEquals("Z", res.getShortestAlphabeticValue());
    }

    // ─── processData: sorted numbers ─────────────────────────────────────────

    @Test
    @DisplayName("Sorted numbers are returned in ascending order")
    void processData_sortedNumbers() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("100", "-50", "0", "25"));

        BfhlResponse res = service.processData(req, "REQ-SORT");

        assertNotNull(res.getSortedNumbers());
        assertEquals(List.of("-50", "0", "25", "100"), res.getSortedNumbers());
    }

    // ─── processData: null data list ─────────────────────────────────────────

    @Test
    @DisplayName("Null data list is treated as empty without throwing")
    void processData_nullDataList() {
        BfhlRequest req = new BfhlRequest();
        req.setData(null);

        BfhlResponse res = service.processData(req, "REQ-NULL");

        assertTrue(res.isSuccess());
        assertEquals(0, res.getNumberCount());
        assertEquals(0, res.getAlphabetCount());
        assertEquals(0, res.getSpecialCharacterCount());
        assertEquals("0", res.getSum());
        assertEquals(0, res.getSummary().getTotalElementsReceived());
    }

    // ─── processData: mixed alphanumeric + special characters in one token ───

    @Test
    @DisplayName("A token mixing letters, digits, and special characters (e.g. 'A1$B2') loses no data")
    void processData_mixedAlphaNumericSpecialToken() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("A1$B2"));

        BfhlResponse res = service.processData(req, "REQ-MIXED");

        // Expect: letters A, B; numbers 1, 2; special character $
        assertEquals(2, res.getAlphabetCount());
        assertTrue(res.getAlphabets().containsAll(List.of("A", "B")));
        assertEquals(2, res.getNumberCount());
        assertTrue(res.getSortedNumbers().containsAll(List.of("1", "2")));
        assertEquals(1, res.getSpecialCharacterCount());
        assertTrue(res.getSpecialCharacters().contains("$"));
    }

    // ─── processData: zero and negative parity ─────────────────────────────

    @Test
    @DisplayName("Zero is classified as even")
    void processData_zeroIsEven() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("0"));

        BfhlResponse res = service.processData(req, "REQ-ZERO");

        assertTrue(res.getEvenNumbers().contains("0"));
        assertFalse(res.getOddNumbers().contains("0"));
    }

    @Test
    @DisplayName("Negative odd numbers are classified as odd")
    void processData_negativeOdd() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("-5"));

        BfhlResponse res = service.processData(req, "REQ-NEGODD");

        assertTrue(res.getOddNumbers().contains("-5"));
    }

    // ─── processData: decimal sum precision ────────────────────────────────

    @Test
    @DisplayName("Decimal sums remain precise (no binary floating-point drift)")
    void processData_decimalSumPrecision() {
        BfhlRequest req = new BfhlRequest();
        req.setData(List.of("0.1", "0.2"));

        BfhlResponse res = service.processData(req, "REQ-DEC");

        assertEquals(0, new java.math.BigDecimal("0.3")
                .compareTo(new java.math.BigDecimal(res.getSum())));
    }
}
