package util;

import java.util.UUID;

public final class StringGenerator {
    private StringGenerator() {
    }

    public static String generateEmailPrefix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
