# AyahAudioUrlResolver — Design & Implementation

---

## What is it?

`AyahAudioUrlResolver` is a **domain service** responsible for building the audio URL for a given Ayah and Reciter. It lives in the domain layer as an interface (port), and its concrete implementations live in the infrastructure layer (adapters).

---

## Design Pattern: Strategy + Port & Adapter

### Strategy Pattern
Different CDNs/APIs have different URL formats. The strategy pattern lets you swap the URL-building logic at runtime or configuration time without changing the domain.

```
AyahAudioUrlResolver (interface)
    ├── EveryAyahUrlResolver       → https://everyayah.com/data/{reciterPath}/{surah}{ayah}.mp3
    ├── IslamicNetworkUrlResolver  → https://cdn.islamic.network/quran/audio/{bitrate}/{reciterId}/{globalAyahNumber}.mp3
    └── (future CDN)              → ...
```

### Port & Adapter (Hexagonal Architecture)
- The **port** is the interface in `domain/service/` — the domain only knows the contract
- The **adapter** is the implementation in `infrastructure/adapter/` — knows the CDN-specific URL pattern

The domain never imports anything from infrastructure. Dependency flows inward.

```
domain/service/AyahAudioUrlResolver.java        ← port (interface)
infrastructure/adapter/EveryAyahUrlResolver.java ← adapter (implementation)
```

---

## Domain Interface (Port)

```java
// domain/service/AyahAudioUrlResolver.java
package com.quranhifd.backend.quran.domain.service;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Reciter;

public interface AyahAudioUrlResolver {
    String resolve(Ayah ayah, Reciter reciter);
}
```

**Why these parameters?**
- `Ayah` carries `SurahId` and `AyahRankInSurah` — enough to identify position
- `Reciter` carries the reciter identity — CDNs organize audio by reciter folder/id

---

## Example: EveryAyah CDN

URL pattern: `https://everyayah.com/data/{reciterPath}/{surah3digits}{ayah3digits}.mp3`

Example: Surah 2, Ayah 255 → `https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/002255.mp3`

```java
// infrastructure/adapter/EveryAyahUrlResolver.java
package com.quranhifd.backend.quran.infrastructure.adapter;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.service.AyahAudioUrlResolver;
import org.springframework.stereotype.Component;

@Component
public class EveryAyahUrlResolver implements AyahAudioUrlResolver {

    private static final String BASE_URL = "https://everyayah.com/data/";

    @Override
    public String resolve(Ayah ayah, Reciter reciter) {
        String surah = String.format("%03d", ayah.getSurahId().value());
        String ayahRank = String.format("%03d", ayah.getAyahRankInSurah().value());
        String reciterPath = reciter.getApiPath(); // e.g. "Abdul_Basit_Murattal_192kbps"

        return BASE_URL + reciterPath + "/" + surah + ayahRank + ".mp3";
    }
}
```

---

## Example: Islamic Network CDN

URL pattern: `https://cdn.islamic.network/quran/audio/{bitrate}/{reciterId}/{globalAyahNumber}.mp3`

Global Ayah number = sum of all ayahs before this surah + ayah rank.

```java
// infrastructure/adapter/IslamicNetworkUrlResolver.java
package com.quranhifd.backend.quran.infrastructure.adapter;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.service.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import org.springframework.stereotype.Component;

@Component
public class IslamicNetworkUrlResolver implements AyahAudioUrlResolver {

    private static final String BASE_URL = "https://cdn.islamic.network/quran/audio/128/";
    private final QuranMetadataProvider metadataProvider;

    public IslamicNetworkUrlResolver(QuranMetadataProvider metadataProvider) {
        this.metadataProvider = metadataProvider;
    }

    @Override
    public String resolve(Ayah ayah, Reciter reciter) {
        int globalAyahNumber = metadataProvider.getGlobalAyahNumber(
            ayah.getSurahId(),
            ayah.getAyahRankInSurah()
        );
        return BASE_URL + reciter.getApiIdentifier() + "/" + globalAyahNumber + ".mp3";
    }
}
```

---

## Folder Structure

```
quran/
├── domain/
│   ├── model/
│   │   ├── Ayah.java
│   │   └── Reciter.java
│   ├── service/
│   │   ├── QuranRules.java
│   │   └── AyahAudioUrlResolver.java   ← port (interface)
│   └── values/
│       └── ...
└── infrastructure/
    ├── adapter/
    │   ├── EveryAyahUrlResolver.java          ← adapter
    │   └── IslamicNetworkUrlResolver.java     ← adapter
    └── provider/
        └── JsonQuranMetadataProvider.java
```

---

## DDD Compliance Checklist

| Rule | Status |
|------|--------|
| Domain interface has no infrastructure imports | ✅ |
| Ayah entity has no URL/CDN knowledge | ✅ |
| URL construction logic is in infrastructure only | ✅ |
| Domain depends on abstractions, not implementations | ✅ |
| Adapters can be swapped without touching domain | ✅ |

---

## When to use which adapter?

You can select the adapter via Spring `@Qualifier` or configuration:

```java
// In your application/use-case layer
@Autowired
@Qualifier("everyAyah")  // or "islamicNetwork"
private AyahAudioUrlResolver audioUrlResolver;
```

Or drive it from config (`application.yaml`):

```yaml
quran:
  audio:
    provider: everyayah  # or islamic-network
```

---

## Summary

- `AyahAudioUrlResolver` is a **domain service interface** (port)
- Implementations are **infrastructure adapters** — one per CDN
- The `Ayah` entity stays pure — it only carries domain data (surah, rank, content)
- Swapping CDNs = swapping the adapter, zero domain changes
