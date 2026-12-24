/*
 * Copyright 2014 the original author or authors.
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


import java.lang.reflect.Method;

import static org.awaitility.core.LambdaErrorMessageGenerator.generateLambdaErrorMessagePrefix;
import static org.awaitility.core.LambdaErrorMessageGenerator.isLambdaClass;

/**
 * Condition implementation which takes an executable assertion which should throw {@link java.lang.AssertionError} on assertion failure.
 *
 * @author Marcin Zajączkowski, 2014-03-28
 * @author Johan Haleby
 * @since 1.6.0
 */
public class AssertionCondition implements Condition<Void> {

    private final ConditionAwaiter conditionAwaiter;

    private Throwable lastFailure;
    private final ConditionEvaluationHandler<Object> conditionEvaluationHandler;

    /**
     * <p>Constructor for AssertionCondition.</p>
     *
     * @param supplier a {@link java.lang.Runnable} object.
     * @param settings a {@link org.awaitility.core.ConditionSettings} object.
     */
    public AssertionCondition(final ThrowingRunnable supplier, final ConditionSettings settings) {
        if (supplier == null) {
            throw new IllegalArgumentException("You must specify a supplier (was null).");
        }

        conditionEvaluationHandler = new ConditionEvaluationHandler<Object>(null, settings) {
            // Only called for polls that completed, so not when the timeout interrupts a poll
            @Override
            public void handleIgnoredException(Throwable throwable) {
                lastFailure = throwable;
                super.handleIgnoredException(throwable);
            }
        };

        final ConditionEvaluator callable = pollInterval -> {
            try {
                supplier.run();
                conditionEvaluationHandler.handleConditionResultMatch(getMatchMessage(supplier, settings.getAlias()), null, pollInterval);
                return new ConditionEvaluationResult(true);
            } catch (AssertionError e) {
                conditionEvaluationHandler.handleConditionResultMismatch(getMismatchMessage(supplier, describeFailure(e), settings.getAlias(), true), null, pollInterval);
                return new ConditionEvaluationResult(false, null, e);
            } catch (Throwable throwable) {
                return CheckedExceptionRethrower.safeRethrow(throwable);
            }
        };
        conditionAwaiter = new ConditionAwaiter(callable, settings) {
            @Override
            protected String getTimeoutMessage() {
                return getMismatchMessage(supplier, describeFailure(lastFailure), settings.getAlias(), false);
            }
        };
    }

    private String getMatchMessage(ThrowingRunnable supplier, String conditionAlias) {
        return generateDescriptionPrefix(supplier, conditionAlias, true) + " reached its end value";
    }

    private String getMismatchMessage(ThrowingRunnable supplier, String exceptionMessage, String conditionAlias, boolean includeAliasIfDefined) {
        if (exceptionMessage != null && exceptionMessage.endsWith(".")) {
            // Remove the "." of the Hamcrest match description since Awaitility adds more
            exceptionMessage = exceptionMessage.substring(0, exceptionMessage.length() - 1);
        }
        return generateDescriptionPrefix(supplier, conditionAlias, includeAliasIfDefined) + " " + exceptionMessage;
    }

    private static String describeFailure(Throwable failure) {
        if (failure == null) {
            return "did not complete";
        }
        try {
            if (failure instanceof AssertionError && failure.getMessage() != null && !failure.getMessage().isEmpty()) {
                return failure.getMessage();
            }
            return "threw " + failure;
        } catch (Throwable ignored) {
            // The failure's own getMessage() or toString() threw, which must not replace the timeout exception
            return "threw " + failure.getClass().getName();
        }
    }

    private String generateDescriptionPrefix(ThrowingRunnable supplier, String conditionAlias, boolean includeAliasIfDefined) {
        String methodDescription = generateMethodDescription(supplier);
        boolean hasAlias = conditionAlias != null;
        if (isLambdaClass(supplier.getClass())) {
            final String prefix;
            if (hasAlias && includeAliasIfDefined) {
                prefix = "Assertion condition with alias " + conditionAlias + " defined as a ";
            } else {
                prefix = "Assertion condition defined as a ";
            }
            return prefix + generateLambdaErrorMessagePrefix(supplier.getClass(), false) + methodDescription;
        }
        return "Assertion condition" + (hasAlias ? " with alias " + conditionAlias : "") + methodDescription;
    }

    private String generateMethodDescription(ThrowingRunnable supplier) {
        String methodDescription = "";
        Method enclosingMethod = null;
        try {
            enclosingMethod = supplier.getClass().getEnclosingMethod();
        } catch (Error ignored) {
            // A java.lang.InternalError could be thrown when using the Groovy extension using Groovy 2.3.7 for some reason. Bug in Groovy?!
        }
        if (enclosingMethod != null) {
            methodDescription = " defined in " + enclosingMethod.toString();
        }
        return methodDescription;
    }

    /**
     * <p>await.</p>
     *
     * @return a {@link java.lang.Void} object.
     */
    public Void await() {
        conditionAwaiter.await(conditionEvaluationHandler);
        return null;
    }

    /**
     * Like {@link #await()} but returns a failed {@link AwaitResult} instead of throwing a {@link ConditionTimeoutException}.
     *
     * @return the result, its value is always <code>null</code>
     */
    AwaitResult<Void> tryAwait() {
        final ConditionTimeoutException timeout = conditionAwaiter.tryAwait(conditionEvaluationHandler);
        return timeout == null ? AwaitResult.success(null) : AwaitResult.failure(null, timeout);
    }
}
