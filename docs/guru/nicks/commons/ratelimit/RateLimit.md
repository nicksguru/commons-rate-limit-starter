# RateLimit

`guru.nicks.commons.ratelimit.RateLimit<T>` — module `rate-limit-starter`.

Bucket configuration for rate limiting: maps input data (a phone number, user ID, ...) to a Bucket4j bucket key and
defines how new buckets are created. Implement one `RateLimit` per business limit and pass it to
[RateLimitService](service/RateLimitService.md).

## Overview

- `getBucketConfiguration()` — returns a Bucket4j `BucketConfiguration` (bandwidth: capacity and refill policy).
- `resolveBucketKey(T data)` — returns the unique bucket name where the attempt count for the given input is stored;
  keys are strings (e.g. normalized phone numbers, user IDs).
- Generic over the input data type `T`.
- Implementations are typically small stateless beans or enums.

## Quick Start

```java
import guru.nicks.commons.ratelimit.RateLimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BucketConfiguration;
import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class OtpSendRateLimit implements RateLimit<String> {

    @Nonnull
    @Override
    public BucketConfiguration getBucketConfiguration() {
        Bandwidth bandwidth = Bandwidth.builder()
                .capacity(5)
                // wait until the whole interval has elapsed, then refill all the tokens at once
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
}
```

Apply it:

```java
import guru.nicks.commons.ratelimit.RateLimit;
import guru.nicks.commons.ratelimit.service.RateLimitService;

import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private final RateLimitService rateLimitService;
    private final OtpSendRateLimit otpSendRateLimit;

    public OtpService(RateLimitService rateLimitService, OtpSendRateLimit otpSendRateLimit) {
        this.rateLimitService = rateLimitService;
        this.otpSendRateLimit = otpSendRateLimit;
    }

    public void sendOtp(String phoneNumber) {
        rateLimitService.limit(phoneNumber, otpSendRateLimit); // throws RateLimitExceededException at the 6th call
        // ... send the OTP
    }
}
```

## Examples

### Keying on an object instead of a raw string

`T` can be any type — extract the identifying attribute inside `resolveBucketKey`:

```java
import guru.nicks.commons.ratelimit.RateLimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BucketConfiguration;
import jakarta.annotation.Nonnull;

import java.time.Duration;

public class LoginRateLimit implements RateLimit<LoginRequest> {

    @Nonnull
    @Override
    public BucketConfiguration getBucketConfiguration() {
        Bandwidth bandwidth = Bandwidth.builder()
                .capacity(10)
                .refillIntervally(10, Duration.ofHours(1))
                .build();

        return BucketConfiguration.builder()
                .addLimit(bandwidth)
                .build();
    }

    @Nonnull
    @Override
    public String resolveBucketKey(@Nonnull LoginRequest request) {
        return "login:" + request.getUsername();
    }
}
```

## Notes

- **Normalize before keying:** the Javadoc warns to normalize input data first (e.g. phone numbers via
  `guru.nicks.commons.utils.text.PhoneNumberUtils.normalizeInternationalPhoneNumber(String)` from `commons-utils`),
  otherwise cosmetically (but not logically) different values are routed to different bucket keys and bypass the
  limit.
- **Keys must be non-blank:** `RateLimitService` rejects blank bucket keys with `IllegalArgumentException`.
- **Bucket storage is distributed:** buckets live in Redis (see
  [CommonsRateLimitAutoConfiguration](config/CommonsRateLimitAutoConfiguration.md)), so limits are shared across all
  application instances.

## See Also

- [RateLimitService](service/RateLimitService.md) — applies a `RateLimit` to input data
- [RateLimitServiceImpl](impl/RateLimitServiceImpl.md) — the implementation
- [CommonsRateLimitAutoConfiguration](config/CommonsRateLimitAutoConfiguration.md) — bean registration
- [Module README](../../../../../README.md)
- Cucumber tests: [RateLimitService.feature](../../../../../src/test/resources/cucumber/RateLimitService.feature)
