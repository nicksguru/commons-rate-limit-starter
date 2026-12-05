# RateLimitServiceImpl

`guru.nicks.commons.ratelimit.impl.RateLimitServiceImpl` — module `rate-limit-starter`.

Default implementation of [RateLimitService](../service/RateLimitService.md), backed by a distributed Bucket4j
`ProxyManager<String>`. Application code injects the interface; this page matters for understanding the runtime
behavior or providing a custom bean.

## Overview

- Single constructor argument: `ProxyManager<String>` (Lombok `@RequiredArgsConstructor`); the
  [auto-configuration](../config/CommonsRateLimitAutoConfiguration.md) wires the Redis-backed instance.
- `limit(T, RateLimit<T>)` resolves the bucket via `proxyManager.builder().build(key, rateLimit::getBucketConfiguration)`
  and consumes one token with `tryConsumeAndReturnRemaining(1L)`.
- On exhaustion throws `guru.nicks.commons.exception.http.RateLimitExceededException` carrying a `Retry-After` header
  (seconds until refill, minimum 1).

## Quick Start

Nothing to do beyond adding the starter — inject the interface:

```java
import guru.nicks.commons.ratelimit.RateLimit;
import guru.nicks.commons.ratelimit.service.RateLimitService;

import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private final RateLimitService rateLimitService; // actually a RateLimitServiceImpl
    private final RateLimit<String> otpSendRateLimit;

    public OtpService(RateLimitService rateLimitService, RateLimit<String> otpSendRateLimit) {
        this.rateLimitService = rateLimitService;
        this.otpSendRateLimit = otpSendRateLimit;
    }

    public void sendOtp(String normalizedPhoneNumber) {
        rateLimitService.limit(normalizedPhoneNumber, otpSendRateLimit);
    }
}
```

## Examples

### Providing a custom implementation

Both the service and the `ProxyManager` beans are `@ConditionalOnMissingBean`, so a custom bean wins:

```java
import guru.nicks.commons.ratelimit.service.RateLimitService;

import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomRateLimitConfig {

    @Bean
    public RateLimitService rateLimitService(ProxyManager<String> proxyManager) {
        return new guru.nicks.commons.ratelimit.impl.RateLimitServiceImpl(proxyManager);
    }
}
```

## Notes

- **Validation:** a `null` `RateLimit` or a blank bucket key is rejected with `IllegalArgumentException`.
- **Retry-After rounding:** when refill is due in less than a second, the header value is rounded up to 1 s; the
  impl logs a warning in that case.
- **Trace-level logging:** bucket keys and remaining tokens are logged only at `TRACE` level — keys may contain
  sensitive data such as phone numbers, so they are deliberately kept out of `DEBUG`.

## See Also

- [RateLimitService](../service/RateLimitService.md) — the interface to inject, with usage examples
- [RateLimit](../RateLimit.md) — defining limits and bucket keys
- [CommonsRateLimitAutoConfiguration](../config/CommonsRateLimitAutoConfiguration.md) — bean registration
- [Module README](../../../../../../README.md)
- Cucumber tests: [RateLimitService.feature](../../../../../../src/test/resources/cucumber/RateLimitService.feature)
