package org.awaitility.core;

import org.awaitility.Awaitility;
import org.junit.After;
import org.junit.Test;

import java.time.Duration;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.pollinterval.FibonacciPollInterval.fibonacci;
import static org.junit.Assert.assertEquals;

public class PollDelayTest {

    @After
    public void tearDown() {
        Awaitility.reset();
    }

    @Test
    public void pollDelayFollowsTheLastPollIntervalGivenWithATimeUnit() {
        ConditionFactory factory = Awaitility.await().pollInterval(2, SECONDS).pollInterval(50, MILLISECONDS);

        assertEquals(Duration.ofMillis(50), factory.generateConditionSettings().getPollDelay());
    }

    @Test
    public void pollDelayFollowsAFixedPollIntervalThatReplacesAnotherKindOfPollInterval() {
        ConditionFactory factory = Awaitility.await().pollInterval(fibonacci()).pollInterval(Duration.ofMillis(50));

        assertEquals(Duration.ofMillis(50), factory.generateConditionSettings().getPollDelay());
    }

    @Test
    public void sharedPollIntervalCanBeShortenedBelowTheTimeout() {
        ConditionFactory shared = Awaitility.with().pollInterval(2, SECONDS);

        ConditionFactory factory = shared.atMost(1, SECONDS).pollInterval(10, MILLISECONDS);

        assertEquals(Duration.ofMillis(10), factory.generateConditionSettings().getPollDelay());
    }

    @Test
    public void explicitPollDelayIsKeptWhenThePollIntervalChanges() {
        ConditionFactory factory = Awaitility.await().pollDelay(10, MILLISECONDS).pollInterval(2, SECONDS);

        assertEquals(Duration.ofMillis(10), factory.generateConditionSettings().getPollDelay());
    }
}
