package com.bfhl.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BfhlResponse {

    // Field is named "success" (not "isSuccess") deliberately: Jackson's default
    // bean-property detection for "isXxx()" boolean getters can register both the
    // stripped name ("success") AND the explicitly @JsonProperty-annotated name
    // ("is_success") as two separate JSON keys when combined with Lombok's @Data-
    // generated getter. Naming the field "success" sidesteps that ambiguity
    // entirely while still serializing to the required "is_success" key.
    @JsonProperty("is_success")
    private boolean success;

    @JsonProperty("request_id")
    private String requestId;

    @JsonProperty("odd_numbers")
    private List<String> oddNumbers;

    @JsonProperty("even_numbers")
    private List<String> evenNumbers;

    @JsonProperty("alphabets")
    private List<String> alphabets;

    @JsonProperty("special_characters")
    private List<String> specialCharacters;

    @JsonProperty("sum")
    private String sum;

    @JsonProperty("largest_number")
    private String largestNumber;

    @JsonProperty("smallest_number")
    private String smallestNumber;

    @JsonProperty("alphabet_count")
    private int alphabetCount;

    @JsonProperty("number_count")
    private int numberCount;

    @JsonProperty("special_character_count")
    private int specialCharacterCount;

    @JsonProperty("contains_duplicates")
    private boolean containsDuplicates;

    @JsonProperty("unique_element_count")
    private Integer uniqueElementCount;

    @JsonProperty("sorted_numbers")
    private List<String> sortedNumbers;

    @JsonProperty("vowel_count")
    private Integer vowelCount;

    @JsonProperty("consonant_count")
    private Integer consonantCount;

    @JsonProperty("alphabet_frequency")
    private Map<String, Integer> alphabetFrequency;

    @JsonProperty("longest_alphabetic_value")
    private String longestAlphabeticValue;

    @JsonProperty("shortest_alphabetic_value")
    private String shortestAlphabeticValue;

    @JsonProperty("processing_time_ms")
    private long processingTimeMs;

    @JsonProperty("summary")
    private Summary summary;

    @Data
    @Builder
    public static class Summary {
        @JsonProperty("total_elements_received")
        private int totalElementsReceived;

        @JsonProperty("valid_elements_processed")
        private int validElementsProcessed;

        @JsonProperty("invalid_elements_ignored")
        private int invalidElementsIgnored;
    }
}
