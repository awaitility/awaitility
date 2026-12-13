/*
 * Copyright 2010 the original author or authors.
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
package org.awaitility.core;

import org.junit.Test;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertEquals;

public class HamcrestToStringFilterTest {

	@Test
	public void removesIsFromToString() throws Exception {
		assertEquals("<4>", HamcrestToStringFilter.filter(is(equalTo(4))));
	}

	@Test
	public void removesNotNotFromToString() throws Exception {
		assertEquals("<4>", HamcrestToStringFilter.filter(not(not((equalTo(4))))));
	}

	@Test
	public void removesAllNotNotsFromToString() throws Exception {
		assertEquals("<4>", HamcrestToStringFilter.filter(not(not(not(not((equalTo(4))))))));
	}

	@Test
	public void removesNotNotButKeepsRemainingNotFromToString() throws Exception {
		assertEquals("not <4>", HamcrestToStringFilter.filter(not(not(not((equalTo(4)))))));
	}

	@Test
	public void removesIsFromAllMatchersInToString() throws Exception {
		assertEquals("(<1> and <2>)", HamcrestToStringFilter.filter(allOf(is(1), is(2))));
	}

	@Test
	public void keepsIsInExpectedString() throws Exception {
		assertEquals("\"This is fine\"", HamcrestToStringFilter.filter(is(equalTo("This is fine"))));
	}

	@Test
	public void keepsNotNotInExpectedString() throws Exception {
		assertEquals("\"not not here\"", HamcrestToStringFilter.filter(equalTo("not not here")));
	}

	@Test
	public void keepsIsInExpectedValue() throws Exception {
		Object value = new Object() {
			@Override
			public String toString() {
				return "Order is shipped";
			}
		};
		assertEquals("<Order is shipped>", HamcrestToStringFilter.filter(is(equalTo(value))));
	}
}