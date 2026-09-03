package lexer;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Reusable Registry maintaining valid privacy functions.
 * Extensible to allow registering additional privacy functions without changing parser logic.
 */
public class PrivacyFunctionRegistry {
    private static final Set<String> FUNCTIONS = new HashSet<>();

    static {
        // Initialize default 11 privacy functions
        FUNCTIONS.add("privacyBudget");
        FUNCTIONS.add("addNoise");
        FUNCTIONS.add("secureAggregate");
        FUNCTIONS.add("dataProtectionLevel");
        FUNCTIONS.add("noiseStrength");
        FUNCTIONS.add("clientTrust");
        FUNCTIONS.add("exposureRisk");
        FUNCTIONS.add("communicationFrequency");
        FUNCTIONS.add("securityBonus");
        FUNCTIONS.add("privacyRisk");
        FUNCTIONS.add("anonymizeData");
    }

    public static boolean isPrivacyFunction(String name) {
        return name != null && FUNCTIONS.contains(name);
    }

    public static Set<String> getFunctions() {
        return Collections.unmodifiableSet(FUNCTIONS);
    }

    public static boolean registerFunction(String name) {
        if (name != null && !name.trim().isEmpty()) {
            return FUNCTIONS.add(name.trim());
        }
        return false;
    }
}
