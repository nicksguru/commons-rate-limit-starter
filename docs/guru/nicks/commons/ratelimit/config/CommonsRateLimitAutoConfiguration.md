# CommonsRateLimitAutoConfiguration

`guru.nicks.commons.ratelimit.config.CommonsRateLimitAutoConfiguration` — module `rate-limit-starter`.

Spring Boot auto-configuration for distributed rate limiting: wires Bucket4j storage into Redis via Redisson and
registers the [RateLimitService](../service/RateLimitService.md) bean. Add the starter and a running Redis — no
application properties of this module are needed.

## Overview

- Registers `RateLimitService` ([RateLimitServiceImpl](../impl/RateLimitServiceImpl.md)) unless the application already
  defines one (`@ConditionalOnMissingBean`).
- Registers a Redisson-backed Bucket4j `ProxyManager<String>` unless one already exists (`@ConditionalOnMissingBean`):
  built with `Bucket4jRedisson.casBasedBuilder(...)`, string key mapper (`Mapper.STRING`), and
  `ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofSeconds(10))` — so buckets are not
  persisted longer than needed to refill all consumed tokens.
- Requires a `RedissonClient` bean (provided by the `commons-redis-starter` dependency, which this starter brings in);
  startup fails without it.
- Redis handles bucket TTL automatically, so — unlike a PostgreSQL-backed setup — no periodic cleanup job is needed.
- No module-specific `application.*` properties; the backend connection is configured via your Redis settings.

## Quick Start

Add the dependency (version managed by the `bom`):

```xml
<dependency>
    <groupId>guru.nicks.commons</groupId>
    <artifactId>rate-limit-starter</artifactId>
</dependency>
```

Define a [RateLimit](../RateLimit.md) bean and inject `RateLimitService`:

```java
import guru.nicks.commons.ratelimit.RateLimit;
import guru.nicks.commons.ratelimit.service.RateLimitService;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BucketConfiguration;
import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class OtpService {

    private final RateLimitService rateLimitService;

    public OtpService(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    public void sendOtp(String normalizedPhoneNumber) {
        rateLimitService.limit(normalizedPhoneNumber, OTP_SEND);
        // 6th call within a minute throws RateLimitExceededException (HTTP 429)
    }

    private final RateLimit<String> OTP_SEND = new RateLimit<>() {

        @Nonnull
        @Override
        public BucketConfiguration getBucketConfiguration() {
            Bandwidth bandwidth = Bandwidth.builder()
                    .capacity(5)
                    .refillIntervally(5, Duration.ofMinutes(1))
                    .build();

            return BucketConfiguration.builder()
                    .addLimit(bandwidth)
                    .build();
        }

        @Nonnull
        @Override
        public String resolveBucketKey(@Nonnull String phoneNumber) {
            return "otp-send:" + phoneNumber;
        }
    };
}
```

## Examples

### Custom bucket storage or service

Both beans back off when you define your own, so you can point Bucket4j at a different `ProxyManager` or swap the
whole service:

```java
import guru.nicks.commons.ratelimit.service.RateLimitService;

import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimitOverrides {

    @Bean
    public ProxyManager<String> bucket4jProxyManager(RedissonClient redissonClient) {
        // your own builder settings; same signature as the auto-configured bean
        return io.github.bucket4j.redis.redisson.Bucket4jRedisson
                .casBasedBuilder(((Redisson) redissonClient).getCommandExecutor())
                .keyMapper(io.github.bucket4j.distributed.serialization.Mapper.STRING)
                .build();
    }

    @Bean
    public RateLimitService rateLimitService(ProxyManager<String> proxyManager) {
        return new guru.nicks.commons.ratelimit.impl.RateLimitServiceImpl(proxyManager);
    }
}
```

## Notes

- **Registered automatically:** the class is annotated `@AutoConfiguration` and listed in
  `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` — never instantiate it manually.
- **Redis dependency:** the `ProxyManager` bean method takes a `RedissonClient`; without the `commons-redis-starter`
  dependency (and a configured Redis) the application context fails to start.
- **Expiration strategy:** `basedOnTimeForRefillingBucketUpToMax(Duration.ofSeconds(10))` keeps stored buckets only as
  long as they may still be refilled — this is what removes the need for expired-bucket cleanup jobs.

## See Also

- [RateLimitService](../service/RateLimitService.md) — the service your code injects
- [RateLimit](../RateLimit.md) — defining limits and bucket keys
- [RateLimitServiceImpl](../impl/RateLimitServiceImpl.md) — the registered implementation
- [Module README](../../../../../../README.md)
- Cucumber tests: [RateLimitService.feature](../../../../../../src/test/resources/cucumber/RateLimitService.feature)
