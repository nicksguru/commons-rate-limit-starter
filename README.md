# [Nicks.Guru](https://nicks.guru) Commons Rate Limit Starter

![Latest version](https://img.shields.io/maven-central/v/guru.nicks.commons/rate-limit-starter?filter=!25.*&label=Latest%20version:&cacheSeconds=10800)
:rocket:
![Release date](https://img.shields.io/maven-central/last-update/guru.nicks.commons/rate-limit-starter?label=&color=orange&cacheSeconds=10800)

Starter for limiting request rate to API components. Based on [Bucket4j](https://github.com/bucket4j/bucket4j)
and PostgreSQL. See Liquibase migration XML [here](src/main/resources/bucket4j-liquibase-migration.xml).

## Versioning

The version format is inspired by [Scalver](https://scalver.org) and looks like `M.yymmdd.N` (in UTC timezone), where:

* `M`  - major version, same as in [SemVer](https://semver.org): starts from 0, increments in case of backwards
  incompatibility
* `yy` - year minus 2000: 25 for 2025, 100 for 2100
* `mm` - month (zero-padded): 01 = Jan, 02 = Feb, 12 = Dec
* `dd` - day of month (zero-padded): 01 to 31
* `N`  - incremental build number, starts from 0 every day

## Usage

See full version history on
[Maven Central](https://central.sonatype.com/namespace/guru.nicks.commons), use as follows:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>guru.nicks.commons</groupId>
            <artifactId>bom</artifactId>
            <!-- 400.* for Sprint Boot 4; 300.* for Spring Boot 3 -->
            <version>400.261119.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>guru.nicks.commons</groupId>
        <artifactId>rate-limit-starter</artifactId>
    </dependency>
</dependencies>
```

## Documentation

To browse the API documentation, click [here](https://nicks.guru/commons/commons-rate-limit-starter/apidocs).

This software adheres to the BDD (Behavior-Driven Development) approach. See module usage examples in Cucumber
test [scenarios](src/test/resources/cucumber/) and [steps](src/test/java/guru/nicks/cucumber/).

### Usage Examples

Copy-paste-ready boilerplate for the classes of this module, one page per class (docs mirror the package structure).

#### `guru.nicks.commons.ratelimit` — rate limiting

| Class                                                       | Purpose                                                                |
|-------------------------------------------------------------|------------------------------------------------------------------------|
| [RateLimit](docs/guru/nicks/commons/ratelimit/RateLimit.md) | Bucket4j bucket configuration and bucket key resolution per input data |

#### `guru.nicks.commons.ratelimit.config` — auto-configuration

| Class                                                                                                              | Purpose                                                                     |
|--------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------|
| [CommonsRateLimitAutoConfiguration](docs/guru/nicks/commons/ratelimit/config/CommonsRateLimitAutoConfiguration.md) | Registers Redis-backed Bucket4j `ProxyManager` and `RateLimitService` beans |

#### `guru.nicks.commons.ratelimit.impl` — implementations

| Class                                                                                  | Purpose                                                                               |
|----------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------|
| [RateLimitServiceImpl](docs/guru/nicks/commons/ratelimit/impl/RateLimitServiceImpl.md) | Distributed rate limiting: consumes one token per call, throws HTTP 429 on exhaustion |

#### `guru.nicks.commons.ratelimit.service` — service interfaces

| Class                                                                             | Purpose                                                                                              |
|-----------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------|
| [RateLimitService](docs/guru/nicks/commons/ratelimit/service/RateLimitService.md) | Applies a `RateLimit` to input data; throws `RateLimitExceededException` when the limit is exhausted |

## AI Tip

Grab a 10% discount on **GLM Coding Plan**.

🚀 Full support for 10+ top coding tools such as Claude Code, Cursor, Cline, Kilo Code, Roo Code.
**[Subscribe now](https://z.ai/subscribe?ic=FQFBJRY7RM)** and take advantage of the limited-time offer.

![score](assets/glm47-score.png)

## Disclaimer

THIS CODE IS PROVIDED "AS IS" WITHOUT WARRANTY OF ANY KIND, EITHER EXPRESSED OR IMPLIED, INCLUDING BUT NOT LIMITED
TO THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE. USE AT YOUR OWN RISK.

Copyright © 2025-2026 [nicks.guru](https://nicks.guru). All rights reserved.
