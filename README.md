![Awaitility](resources/Awaitility_logo_red_small.png) 

[![Build Status](https://github.com/awaitility/awaitility/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/awaitility/awaitility/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/org.awaitility/awaitility)](https://central.sonatype.com/artifact/org.awaitility/awaitility)

Testing asynchronous systems is hard. Not only does it require handling threads, timeouts, and concurrency issues, but the intent of the test code can be obscured by all these details. Awaitility is a DSL that allows you to express expectations of an asynchronous system in a concise and easy-to-read manner. For example:

```java
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.is;

@Test
void activatesNewCustomer() {
    // Sign up a customer. Activation happens asynchronously, e.g. in a message listener
    String id = signupService.signUp("jane@example.com");

    // Wait at most 5 seconds until the customer is active
    await().atMost(Duration.ofSeconds(5))
           .until(() -> customers.statusOf(id), is(ACTIVE));
}
```

## News
* 2026-11-27: Awaitility `4.4.0` is released with [untilOrTimeout](https://www.awaitility.org/docs/usage/timeouts/#awaiting-without-throwing-on-timeout) to wait without throwing on timeout, [untilThrown](https://www.awaitility.org/docs/usage/exceptions/#wait-until-an-exception-is-thrown), a [during](https://www.awaitility.org/docs/usage/timeouts/#assert-that-a-value-is-maintained) that works with the default timeout, timeout messages and callbacks, and more. It also includes everything planned for 4.3.1, which was never published. See [release notes](https://www.awaitility.org/release-notes/4-4/) and [changelog](https://raw.githubusercontent.com/awaitility/awaitility/master/changelog.txt) for details.
* 2025-02-21: Awaitility `4.3.0` is released with better Kotlin time support and a new way of using [untilAsserted](https://www.awaitility.org/docs/usage/assertions/). See [changelog](https://raw.githubusercontent.com/awaitility/awaitility/master/changelog.txt) for details. 
  
[Older news](https://www.awaitility.org/news/#older-news)

## Documentation

The documentation is at [www.awaitility.org](https://www.awaitility.org/docs/).

* [Getting started](https://www.awaitility.org/docs/getting-started/)
* [Usage Guide](https://www.awaitility.org/docs/usage/) (see the [legacy usage guide](https://www.awaitility.org/docs/legacy/usage/) for Awaitility 3.x and below)
* [Release Notes](https://www.awaitility.org/release-notes/)
* [Awaitility Javadoc](http://www.javadoc.io/doc/org.awaitility/awaitility/4.4.0)

## Links
* [Change log](https://github.com/awaitility/awaitility/raw/master/changelog.txt)
* Awaitility on [Open Hub](https://www.openhub.net/p/awaitility)
* [Mailing list](http://groups.google.com/group/awaitility) for questions and support

<a href="https://www.buymeacoffee.com/johanhaleby" target="_blank"><img src="https://cdn.buymeacoffee.com/buttons/arial-blue.png" alt="Buy Me A Coffee" style="height: 42px !important;width: 180px !important;" height="42px" width="180px"></a>
