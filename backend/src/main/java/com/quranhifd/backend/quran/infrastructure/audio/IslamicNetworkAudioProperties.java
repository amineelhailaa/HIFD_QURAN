package com.quranhifd.backend.quran.infrastructure.audio;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.util.Objects;

@ConfigurationProperties(prefix = "audio.providers.islamic-network")
public record IslamicNetworkAudioProperties(URI baseUrl) {

    public IslamicNetworkAudioProperties {
        Objects.requireNonNull(baseUrl, "Islamic Network audio base URL must not be null");
    }
}
