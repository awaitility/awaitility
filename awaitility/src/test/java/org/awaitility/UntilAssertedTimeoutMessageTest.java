/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.awaitility;

import org.awaitility.core.ConditionFactory;
import org.awaitility.core.ConditionTimeoutException;
import org.awaitility.core.ThrowingRunnable;
import org.junit.Before;
import org.junit.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class UntilAssertedTimeoutMessageTest {

    @Before
    public void setup() {
        Awaitility.reset();
    }

    @Test(timeout = 2000)
    public void showsTheErrorWhenTheAssertionErrorHasNoMessage() {
        assertThat(timeoutMessage(await(), () -> assertTrue(false)))
                .endsWith(" threw java.lang.AssertionError within 500 milliseconds.");
    }

    @Test(timeout = 2000)
    public void showsTheErrorWhenTheMessageOfTheAssertionErrorIsEmpty() {
        assertThat(timeoutMessage(await(), () -> {
            throw new AssertionError("");
        })).contains(" threw java.lang.AssertionError");
    }

    @Test(timeout = 2000)
    public void showsTheIgnoredExceptionWhenNoAssertionFailed() {
        assertThat(timeoutMessage(await().ignoreExceptions(), () -> {
            throw new IllegalStateException("connection refused");
        })).endsWith(" threw java.lang.IllegalStateException: connection refused within 500 milliseconds.");
    }

    @Test(timeout = 2000)
    public void showsTheClassOfTheIgnoredExceptionWhenItsMessageCannotBeRead() {
        assertThat(timeoutMessage(await().ignoreExceptions(), () -> {
            throw new ExceptionWithBrokenMessage();
        })).endsWith(" threw " + ExceptionWithBrokenMessage.class.getName() + " within 500 milliseconds.");
    }

    @Test(timeout = 2000)
    public void showsTheLastFailureWhenAnExceptionIsIgnoredAfterAFailedAssertion() {
        AtomicInteger polls = new AtomicInteger();

        assertThat(timeoutMessage(await().ignoreExceptions(), () -> {
            if (polls.incrementAndGet() == 1) {
                assertEquals(3, 1);
            }
            throw new IllegalStateException("connection refused");
        })).endsWith(" threw java.lang.IllegalStateException: connection refused within 500 milliseconds.");
    }

    @Test(timeout = 2000)
    public void saysThatTheAssertionDidNotCompleteWhenTheFirstPollIsStillRunning() {
        assertThat(timeoutMessage(await().ignoreExceptions(), () -> Thread.sleep(1500)))
                .endsWith(" did not complete within 500 milliseconds.");
    }

    @Test(timeout = 2000)
    public void showsThePreviousFailureWhenALaterPollIsStillRunning() {
        AtomicInteger polls = new AtomicInteger();

        assertThat(timeoutMessage(await().ignoreExceptions(), () -> {
            if (polls.incrementAndGet() > 1) {
                Thread.sleep(1500);
            }
            assertEquals(3, 1);
        })).endsWith(" expected:<3> but was:<1> within 500 milliseconds.");
    }

    private static String timeoutMessage(ConditionFactory await, ThrowingRunnable assertion) {
        return catchThrowableOfType(ConditionTimeoutException.class, () ->
                await.pollInterval(Duration.ofMillis(20)).atMost(Duration.ofMillis(500)).untilAsserted(assertion)).getMessage();
    }

    private static class ExceptionWithBrokenMessage extends RuntimeException {
        @Override
        public String getMessage() {
            throw new IllegalStateException("message is broken");
        }
    }
}
