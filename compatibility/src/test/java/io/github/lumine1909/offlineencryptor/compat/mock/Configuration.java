package io.github.lumine1909.offlineencryptor.compat.mock;

public class Configuration {

    public static boolean isProxyEnabled = false;

    static {
        // Init
        MockServer server = MockServer.INSTANCE;
    }
}
