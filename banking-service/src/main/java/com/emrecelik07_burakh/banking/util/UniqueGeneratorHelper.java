package com.emrecelik07_burakh.banking.util;

import java.util.Random;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class UniqueGeneratorHelper {

    public static String generateUniqueValue(Supplier<String> generator, Predicate<String> existsChecker) {
        String value;
        do {
            value = generator.get();
        } while (existsChecker.test(value));
        return value;
    }

    public static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}