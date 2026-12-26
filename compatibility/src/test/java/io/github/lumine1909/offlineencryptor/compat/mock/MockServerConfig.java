package io.github.lumine1909.offlineencryptor.compat.mock;

import io.papermc.paper.configuration.ServerConfiguration;

public class MockServerConfig implements ServerConfiguration {

    public static final MockServerConfig INSTANCE = new MockServerConfig();

    private MockServerConfig() {
    }

    @Override
    public boolean isProxyOnlineMode() {
        return false;
    }

    @Override
    public boolean isProxyEnabled() {
        return Configuration.isProxyEnabled;
    }
}
