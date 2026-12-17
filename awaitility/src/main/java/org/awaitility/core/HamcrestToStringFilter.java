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

import org.hamcrest.Matcher;

import java.util.LinkedList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The Class HamcrestToStringFilter.
 */
class HamcrestToStringFilter {
	private static final List<Pattern> wordsToRemove = new LinkedList<Pattern>();
	static {
		wordsToRemove.add(Pattern.compile("\\bnot not "));
		wordsToRemove.add(Pattern.compile("\\bis "));
	}

	/**
	 * Filter words from the <code>matcher.toString()</code> so it looks nicer
	 * when printed out. E.g. "not not" is removed and "is" are removed.
	 * 
	 * @param matcher
	 *            the matcher
	 * @return A filtered version of the {@link Matcher#toString()}.
	 */
	static String filter(Matcher<?> matcher) {
		String matcherToString = matcher.toString();
		// Only filter the matcher's own words, not the values it describes ("..." or <...>)
		StringBuilder filtered = new StringBuilder();
		int textStart = 0;
		int index = 0;
		while (index < matcherToString.length()) {
			int valueEnd = findEndOfValue(matcherToString, index);
			if (valueEnd > index) {
				filtered.append(removeWords(matcherToString.substring(textStart, index)));
				filtered.append(matcherToString, index, valueEnd);
				textStart = valueEnd;
				index = valueEnd;
			} else {
				index++;
			}
		}
		filtered.append(removeWords(matcherToString.substring(textStart)));
		return filtered.toString();
	}

	private static String removeWords(String text) {
		for (Pattern wordToRemove : wordsToRemove) {
			text = wordToRemove.matcher(text).replaceAll("");
		}
		return text;
	}

	/**
	 * @return the index after the quoted string or &lt;value&gt; that starts at <code>start</code>, or <code>start</code> if none does
	 */
	private static int findEndOfValue(String text, int start) {
		char first = text.charAt(start);
		if (first == '"') {
			for (int i = start + 1; i < text.length(); i++) {
				char c = text.charAt(i);
				if (c == '\\') {
					i++;
				} else if (c == '"') {
					return i + 1;
				}
			}
		} else if (first == '<') {
			int depth = 0;
			for (int i = start; i < text.length(); i++) {
				char c = text.charAt(i);
				if (c == '<') {
					depth++;
				} else if (c == '>' && --depth == 0) {
					return i + 1;
				}
			}
		}
		return start;
	}
}
