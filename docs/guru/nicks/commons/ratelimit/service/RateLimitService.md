# RateLimitService

`guru.nicks.commons.ratelimit.service.RateLimitService` — module `rate-limit-starter`.

Performs rate limiting: consumes one token from the bucket resolved for the given data, or throws
`guru.nicks.commons.exception.http.RateLimitExceededException` (HTTP 429) when the limit is exhausted. Call it at the
entrance of business operations (send OTP, login attempt, ...) with a [RateLimit](../RateLimit.md) definition.

## Overview

- Single method: `<T> void limit(T data, RateLimit<T> rateLimit)`.
- One call = one consumed token; the bucket key comes from `rateLimit.resolveBucketKey(data)`.
- On exhaustion throws `RateLimitExceededException` — a `BusinessException` mapped to HTTP 429 whose response carries
  a `Retry-After` header with the number of seconds to wait.
- Designed to be called in service code, not as a servlet filter: a filter would have to read and rewind the whole
  request body, which experiments show costs ~280 ms per request.

## Quick Start

```java
import guru.nicks.commons.exception.http.RateLimitExceededException;
import guru.nicks.commons.ratelimit.RateLimit;
import guru.nicks.commons.ratelimit.service.RateLimitService;

import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private final RateLimitService rateLimitService;
    private final RateLimit<String> otpSendRateLimit;

    public OtpService(RateLimitService rateLimitService, RateLimit<String> otpSendRateLimit) {
        this.rateLimitService = rateLimitService;
        this.otpSendRateLimit = otpSendRateLimit;
    }

    public void sendOtp(String normalizedPhoneNumber) {
        try {
            rateLimitService.limit(normalizedPhoneNumber, otpSendRateLimit);
        } catch (RateLimitExceededException e) {
            // e carries the Retry-After header value (seconds); translate or rethrow as needed
            throw e;
        }
        // ... send the OTP
    }
}
```

(The `RateLimit` bean in this example is defined in [RateLimit](../RateLimit.md) — Quick Start.)

## Examples

### Letting the exception mapping handle HTTP

`RateLimitExceededException` is a `guru.nicks.commons.exception.http.BusinessException` with root HTTP status 429, so
in REST layers you can simply let it propagate — the response already contains the `Retry-After` header:

```java
import guru.nicks.commons.ratelimit.RateLimit;
import guru.nicks.commons.ratelimit.service.RateLimitService;

import org.springframework.stereotype.Service;

@Service
public class PasswordResetService {

    private final RateLimitService rateLimitService;
    private final RateLimit<String> passwordResetRateLimit;

    public PasswordResetService(RateLimitService rateLimitService,
            RateLimit<String> passwordResetRateLimit) {
        this.rateLimitService = rateLimitService;
        this.passwordResetRateLimit = passwordResetRateLimit;
    }

    public void requestReset(String normalizedEmail) {
        // no catch: the framework turns RateLimitExceededException into HTTP 429 + Retry-After
        rateLimitService.limit(normalizedEmail, passwordResetRateLimit);
    }
}
```

## Notes

- **Why not a servlet filter:** per the Javadoc, filtering each HTTP request would require reading the whole request
  body and pushing it back for the controllers, introducing a noticeable (~280 ms) delay — hence the service-call
  approach.
- **One token per call:** `limit(...)` always consumes exactly one token; there is no variant for multiple tokens.
- **Retry-After rounding:** when the wait time is positive but below one second, the reported value is rounded up to
  1 s (0 would mean 'can retry immediately').
- **Blank keys rejected:** if `resolveBucketKey(Object)` returns a blank string, `IllegalArgumentException` is thrown.

## See Also

- [RateLimit](../RateLimit.md) — define the limit and the bucket key
- [RateLimitServiceImpl](../impl/RateLimitServiceImpl.md) — the implementation behind the bean
- [CommonsRateLimitAutoConfiguration](../config/CommonsRateLimitAutoConfiguration.md) — how the bean is registered
- [Module README](../../../../../../README.md)
- Cucumber tests: [RateLimitService.feature](../../../../../../src/test/resources/cucumber/RateLimitService.feature)
