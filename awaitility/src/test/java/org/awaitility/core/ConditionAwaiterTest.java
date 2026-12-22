
package org.awaitility.core;

import org.junit.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.Assert.assertThrows;

public class ConditionAwaiterTest {


    /**
     * Asserts that https://github.com/awaitility/awaitility/issues/95 is resolved
     */
    @Test public void
    calculates_a_duration_of_1_nano_when_system_nano_time_is_skewed() {
        Duration duration = ConditionAwaiter.calculateConditionEvaluationDuration(Duration.ofNanos(10000000L), System.nanoTime(), 0, Duration.ofNanos(0), Duration.ofNanos(0));

        assertThat(duration.toNanos(), is(1L));
    }


    @Test public void atLeastIncludesPollDelayWithPollInterval() {
        long start = System.currentTimeMillis();
        await()
                .pollDelay(Duration.ofMillis(100))
                .pollInterval(Duration.ofMillis(50))
                .atLeast(Duration.ofMillis(1000))
                .until(() -> System.currentTimeMillis() - start > 1050);
    }

    /**
     * Asserts that https://github.com/awaitility/awaitility/issues/152 is resolved
     */
    @Test public void
    originalUncaughtExceptionHandlerIsSetBackAfterConditionEvaluation() {
        Thread.UncaughtExceptionHandler originalUncaughtExceptionHandler = (t, e) -> {};
        Thread.setDefaultUncaughtExceptionHandler(originalUncaughtExceptionHandler);

        final AtomicInteger count = new AtomicInteger(0);
        await().until(() -> {
            count.incrementAndGet();
            return count.get() > 1;
        });

        assertThat(Thread.getDefaultUncaughtExceptionHandler(), is(originalUncaughtExceptionHandler));
    }

    @Test
    public void shouldHandleImmediateResultWithAtMost(){
        await().atMost(Duration.ofMillis(10)).pollInterval(Duration.ofMillis(5)).until(() -> true);
    }

    @Test
    public void timesOutWhenPollIntervalExceedsTimeout() {
        AtomicInteger polls = new AtomicInteger();
        long start = System.nanoTime();
        assertThrows(ConditionTimeoutException.class, () ->
                await().pollDelay(Duration.ZERO).pollInterval(Duration.ofSeconds(5))
                        .atMost(Duration.ofMillis(300)).until(() -> polls.incrementAndGet() == 2));

        assertThat(Duration.ofNanos(System.nanoTime() - start), lessThan(Duration.ofSeconds(2)));
        assertThat(polls.get(), is(1));
    }

    @Test
    public void timesOutWhenPollIntervalExceedsRemainingTime() {
        AtomicInteger polls = new AtomicInteger();
        long start = System.nanoTime();
        assertThrows(ConditionTimeoutException.class, () ->
                await().pollDelay(Duration.ZERO).pollInterval(Duration.ofSeconds(2))
                        .atMost(Duration.ofSeconds(3)).until(() -> polls.incrementAndGet() == 3));

        assertThat(Duration.ofNanos(System.nanoTime() - start), lessThan(Duration.ofMillis(3800)));
        assertThat(polls.get(), is(2));
    }

    @Test
    public void succeedsOnSecondPollBeforeTimeout() {
        AtomicInteger polls = new AtomicInteger();
        await().pollDelay(Duration.ZERO).pollInterval(Duration.ofMillis(10))
                .atMost(Duration.ofSeconds(2)).until(() -> polls.incrementAndGet() == 2);
        assertThat(polls.get(), is(2));
    }

    @Test
    public void succeedsOnSecondPollWhenWaitingForever() {
        AtomicInteger polls = new AtomicInteger();
        await().pollDelay(Duration.ZERO).pollInterval(Duration.ofMillis(10))
                .forever().until(() -> polls.incrementAndGet() == 2);
        assertThat(polls.get(), is(2));
    }

    @Test
    public void decapitalizeHandlesNullAndEmptyStrings() {
        assertThat(ConditionAwaiter.decapitalize(null), is(""));
        assertThat(ConditionAwaiter.decapitalize(""), is(""));
        assertThat(ConditionAwaiter.decapitalize("Hello"), is("hello"));
    }
}