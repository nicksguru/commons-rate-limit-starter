package guru.nicks.commons.ratelimit;

import guru.nicks.commons.ratelimit.service.RateLimitService;
import guru.nicks.commons.utils.text.PhoneNumberUtils;

import io.github.bucket4j.BucketConfiguration;

/**
 * Bucket configuration for rate limiting. Remember to normalize the input data (for example, phone numbers with
 * {@link PhoneNumberUtils#normalizeInternationalPhoneNumber(String)}) to prevent cosmetically (but not logically)
 * different values from being routed to different bucket keys.
 *
 * @param <T> input data type
 * @see RateLimitService
 */
public interface RateLimit<T> {

    /**
     * Defines how to create a new bucket.
     *
     * @return bucket configuration
     */
    BucketConfiguration getBucketConfiguration();

    /**
     * Defines the key (unique bucket name) where the number of attempts for the given input data is stored.
     * <p>
     * WARNING: the final bucket key is prefixed with {@link #getBucketKeyScope()}, which prevents two different
     * {@link RateLimit} definitions producing the same key from silently sharing one bucket.
     *
     * @param data for example, a phone number or an object where the phone number is a property (remember to normalize
     *             it before calling this method)
     * @return bucket key, unique within the scope
     */
    String resolveBucketKey(T data);

    /**
     * Scope which, together with {@link #resolveBucketKey(Object)}, forms the final bucket key. The reason to have it
     * is to prevent two different {@link RateLimit} definitions (e.g. 'SMS per phone' and 'login attempts per phone')
     * from silently sharing one bucket if they produce the same key - in that case, the configuration of the
     * first-created bucket would govern both, i.e. one limit would bypass the other.
     * <p>
     * By default, the implementing class's simple name is used. This is stable for named classes, but NOT for lambdas
     * or anonymous classes - override this method in such cases.
     *
     * @return scope, stable across app restarts and instances
     */
    default String getBucketKeyScope() {
        return getClass().getSimpleName();
    }

}
