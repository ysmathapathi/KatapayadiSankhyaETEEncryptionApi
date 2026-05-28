package com.katapayadi;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class KatapayadiUtils {
    private static final Map<String, List<String>> DIGIT_TO_KATAPAYADI = Map.of(
        "0", List.of("ञ", "न"),
        "1", List.of("क", "ट", "प", "य"),
        "2", List.of("ख", "ठ", "फ", "र"),
        "3", List.of("ग", "ड", "ब", "ल"),
        "4", List.of("घ", "ढ", "भ", "व"),
        "5", List.of("ङ", "ण", "म", "श"),
        "6", List.of("च", "त", "स"),
        "7", List.of("छ", "थ", "ष"),
        "8", List.of("ज", "द", "ह"),
        "9", List.of("झ", "ध")
    );

    private static final Map<String, String> KATAPAYADI_TO_DIGIT = new HashMap<>() {{
        DIGIT_TO_KATAPAYADI.forEach((digit, chars) -> chars.forEach(ch -> put(ch, digit)));
    }};

    private static final Random RANDOM = new Random();

    public static String digitsToSanskrit(String decimalString) {
        StringBuilder builder = new StringBuilder();
        for (char digit : decimalString.toCharArray()) {
            List<String> options = DIGIT_TO_KATAPAYADI.get(String.valueOf(digit));
            if (options == null) {
                throw new IllegalArgumentException("Invalid digit: " + digit);
            }
            builder.append(options.get(RANDOM.nextInt(options.size())));
        }
        return builder.toString();
    }

    public static String sanskritToDigits(String phrase) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < phrase.length(); i++) {
            String digit = KATAPAYADI_TO_DIGIT.get(String.valueOf(phrase.charAt(i)));
            if (digit == null) {
                throw new IllegalArgumentException("Unsupported Katapayadi character: " + phrase.charAt(i));
            }
            builder.append(digit);
        }
        return builder.toString();
    }
}
