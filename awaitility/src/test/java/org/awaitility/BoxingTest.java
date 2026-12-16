/*
 * Copyright 2019 the original author or authors.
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

import org.awaitility.core.ConditionTimeoutException;
import org.junit.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.greaterThan;

@SuppressWarnings("UnnecessaryBoxing")
public class BoxingTest {

    @Test
    public void non_primitive_numbers_are_successfully_matched_against_their_primitive_counter_parts() {
        AtomicInteger ai = new AtomicInteger(0);

        new Thread(() -> {
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            ai.set(3);
        }).start();

        await().until(() -> new Integer(ai.get()), greaterThan(2));
    }

    @Test(timeout = 2000)
    public void callable_returning_null_instead_of_boolean_is_not_fulfilled_until_it_returns_true() {
        AtomicInteger calls = new AtomicInteger(0);

        await().pollInterval(Duration.ofMillis(10)).until(() -> calls.incrementAndGet() < 3 ? null : Boolean.TRUE);
    }

    @Test(timeout = 2000, expected = ConditionTimeoutException.class)
    public void callable_always_returning_null_instead_of_boolean_times_out() {
        await().atMost(Duration.ofMillis(200)).until(() -> (Boolean) null);
    }
}
