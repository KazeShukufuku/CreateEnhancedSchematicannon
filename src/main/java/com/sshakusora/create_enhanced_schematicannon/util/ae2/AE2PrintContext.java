package com.sshakusora.create_enhanced_schematicannon.util.ae2;

public class AE2PrintContext {
    private static final ThreadLocal<Boolean> SKIPPING_MISSING = ThreadLocal.withInitial(() -> false);

    public static void setSkippingMissing(boolean skippingMissing) {
        SKIPPING_MISSING.set(skippingMissing);
    }

    public static boolean isSkippingMissing() {
        return SKIPPING_MISSING.get();
    }

    public static void clear() {
        SKIPPING_MISSING.remove();
    }
}
