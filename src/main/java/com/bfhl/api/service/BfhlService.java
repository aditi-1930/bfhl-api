package com.bfhl.api.service;

import com.bfhl.api.dto.BfhlRequest;
import com.bfhl.api.dto.BfhlResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BfhlService implements BfhlServiceInterface {

    private static final Set<Character> VOWELS = Set.of('A', 'E', 'I', 'O', 'U');

    @Override
    public BfhlResponse processData(BfhlRequest request, String requestId) {
        long startTime = System.currentTimeMillis();
        log.info("Processing request with id: {}", requestId);

        List<Object> rawData = request.getData() != null ? request.getData() : Collections.emptyList();
        int totalReceived = rawData.size();

        // Sanitize: remove nulls, empty, whitespace-only
        List<String> sanitized = sanitizeInput(rawData);
        int validProcessed = sanitized.size();
        int invalidIgnored = totalReceived - validProcessed;

        // Detect duplicates before dedup
        Set<String> seen = new LinkedHashSet<>();
        boolean containsDuplicates = false;
        for (String s : sanitized) {
            if (!seen.add(s)) {
                containsDuplicates = true;
            }
        }
        List<String> deduped = new ArrayList<>(seen);
        int uniqueElementCount = deduped.size();

        // Categorize elements
        List<BigDecimal> numbers = new ArrayList<>();
        List<String> alphabetStrings = new ArrayList<>();  // for response alphabets field
        List<Character> allAlphaChars = new ArrayList<>(); // for counting/frequency
        List<String> specialCharacters = new ArrayList<>();

        for (String element : deduped) {
            if (isNumber(element)) {
                numbers.add(new BigDecimal(element));
            } else if (isAlphabetic(element)) {
                alphabetStrings.add(element.toUpperCase());
                for (char c : element.toUpperCase().toCharArray()) {
                    allAlphaChars.add(c);
                }
            } else {
                // Mixed token (alphanumeric, or alphanumeric+special, etc.):
                // scan character-by-character so no digit/letter is ever silently
                // dropped just because a special character also appears in the
                // same token (e.g. "A1$B2"). Consecutive digits form one number,
                // exactly like a pure alphanumeric token such as "A1B2".
                StringBuilder currentNum = new StringBuilder();
                for (char c : element.toCharArray()) {
                    if (Character.isDigit(c)) {
                        currentNum.append(c);
                    } else {
                        if (currentNum.length() > 0) {
                            numbers.add(new BigDecimal(currentNum.toString()));
                            currentNum.setLength(0);
                        }
                        if (Character.isLetter(c)) {
                            char upper = Character.toUpperCase(c);
                            alphabetStrings.add(String.valueOf(upper));
                            allAlphaChars.add(upper);
                        } else if (!Character.isWhitespace(c)) {
                            specialCharacters.add(String.valueOf(c));
                        }
                    }
                }
                // flush trailing digit run
                if (currentNum.length() > 0) {
                    numbers.add(new BigDecimal(currentNum.toString()));
                }
            }
        }

        // Numbers processing
        List<String> oddNumbers = new ArrayList<>();
        List<String> evenNumbers = new ArrayList<>();
        BigDecimal sum = BigDecimal.ZERO;

        for (BigDecimal n : numbers) {
            sum = sum.add(n);
            // Odd/even based on integer part only (ignore decimals and sign)
            BigDecimal intPart = n.abs().setScale(0, java.math.RoundingMode.DOWN);
            if (intPart.remainder(new BigDecimal("2")).compareTo(BigDecimal.ZERO) == 0) {
                evenNumbers.add(stripTrailingZeros(n));
            } else {
                oddNumbers.add(stripTrailingZeros(n));
            }
        }

        BigDecimal largest = numbers.isEmpty() ? null : numbers.stream().max(Comparator.naturalOrder()).orElse(null);
        BigDecimal smallest = numbers.isEmpty() ? null : numbers.stream().min(Comparator.naturalOrder()).orElse(null);

        List<String> sortedNumbers = numbers.stream()
                .sorted()
                .map(this::stripTrailingZeros)
                .collect(Collectors.toList());

        // Alphabet processing
        int vowelCount = 0;
        int consonantCount = 0;
        Map<String, Integer> alphabetFrequency = new LinkedHashMap<>();
        for (char c : allAlphaChars) {
            String key = String.valueOf(c);
            alphabetFrequency.merge(key, 1, Integer::sum);
            if (VOWELS.contains(c)) vowelCount++;
            else consonantCount++;
        }

        // Longest / shortest from pure alphabetic input strings only
        List<String> pureAlphaStrings = deduped.stream()
                .filter(this::isAlphabetic)
                .map(String::toUpperCase)
                .collect(Collectors.toList());

        String longestAlpha = pureAlphaStrings.stream()
                .max(Comparator.comparingInt(String::length)).orElse(null);
        String shortestAlpha = pureAlphaStrings.stream()
                .min(Comparator.comparingInt(String::length)).orElse(null);

        long processingTime = System.currentTimeMillis() - startTime;

        log.info("Request {} processed in {}ms. Numbers:{}, Alphabets:{}, Specials:{}",
                requestId, processingTime, numbers.size(), alphabetStrings.size(), specialCharacters.size());

        return BfhlResponse.builder()
                .success(true)
                .requestId(requestId)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabetStrings)
                .specialCharacters(specialCharacters)
                .sum(stripTrailingZeros(sum))
                .largestNumber(largest != null ? stripTrailingZeros(largest) : null)
                .smallestNumber(smallest != null ? stripTrailingZeros(smallest) : null)
                .alphabetCount(allAlphaChars.size())
                .numberCount(numbers.size())
                .specialCharacterCount(specialCharacters.size())
                .containsDuplicates(containsDuplicates)
                .uniqueElementCount(containsDuplicates ? uniqueElementCount : null)
                .sortedNumbers(sortedNumbers.isEmpty() ? null : sortedNumbers)
                .vowelCount(vowelCount > 0 ? vowelCount : null)
                .consonantCount(consonantCount > 0 ? consonantCount : null)
                .alphabetFrequency(alphabetFrequency.isEmpty() ? null : alphabetFrequency)
                .longestAlphabeticValue(longestAlpha)
                .shortestAlphabeticValue(shortestAlpha)
                .processingTimeMs(processingTime)
                .summary(BfhlResponse.Summary.builder()
                        .totalElementsReceived(totalReceived)
                        .validElementsProcessed(validProcessed)
                        .invalidElementsIgnored(invalidIgnored)
                        .build())
                .build();
    }

    private String stripTrailingZeros(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    @Override
    public boolean isNumber(String value) {
        if (value == null || value.isBlank()) return false;
        try {
            new BigDecimal(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean isAlphabetic(String value) {
        if (value == null || value.isBlank()) return false;
        return value.chars().allMatch(Character::isLetter);
    }

    @Override
    public boolean isAlphanumeric(String value) {
        if (value == null || value.isBlank()) return false;
        boolean hasLetter = false, hasDigit = false;
        for (char c : value.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else return false;
        }
        return hasLetter && hasDigit;
    }

    @Override
    public boolean isSpecialCharacter(String value) {
        if (value == null || value.isBlank()) return false;
        return value.chars().allMatch(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c));
    }

    @Override
    public List<String> sanitizeInput(List<Object> rawData) {
        if (rawData == null) return Collections.emptyList();
        return rawData.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());
    }
}
