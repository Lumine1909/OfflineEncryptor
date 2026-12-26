package io.github.lumine1909.offlineencryptor.compat.mock;

import io.papermc.paper.ServerBuildInfo;
import net.kyori.adventure.key.Key;

import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;

public class MockServerBuildInfo implements ServerBuildInfo {

    @Override
    public Key brandId() {
        return Key.key("");
    }

    @Override
    public boolean isBrandCompatible(Key brandId) {
        return true;
    }

    @Override
    public String brandName() {
        return "";
    }

    @Override
    public String minecraftVersionId() {
        return "";
    }

    @Override
    public String minecraftVersionName() {
        return "";
    }

    @Override
    public OptionalInt buildNumber() {
        return OptionalInt.of(0);
    }

    @Override
    public Instant buildTime() {
        return Instant.MIN;
    }

    @Override
    public Optional<String> gitBranch() {
        return Optional.of("");
    }

    @Override
    public Optional<String> gitCommit() {
        return Optional.of("");
    }

    @Override
    public String asString(StringRepresentation representation) {
        return "";
    }
}
