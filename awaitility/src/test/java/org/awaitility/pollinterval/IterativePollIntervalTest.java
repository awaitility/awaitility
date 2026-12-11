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

package org.awaitility.pollinterval;

import org.junit.Test;

import java.time.Duration;
import java.util.function.Function;

import static org.awaitility.pollinterval.IterativePollInterval.iterative;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;

public class IterativePollIntervalTest {

    @Test
    public void equalsAndHashCodeHandleNullStartDuration() {
        Function<Duration, Duration> fn = d -> d.plusMillis(100);
        IterativePollInterval first = iterative(fn);
        IterativePollInterval second = iterative(fn);
        IterativePollInterval withStart = iterative(fn, Duration.ofMillis(50));

        assertThat(first, equalTo(second));
        assertThat(first.hashCode(), equalTo(second.hashCode()));
        assertThat(first, not(equalTo(withStart)));
        assertThat(withStart, not(equalTo(first)));
    }
}
