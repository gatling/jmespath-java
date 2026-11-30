/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

@SuppressWarnings("serial")
public class ArityException extends FunctionCallException {
  public ArityException(Function function, int numArguments) {
    this(function, numArguments, null);
  }

  public ArityException(Function function, int numArguments, Throwable cause) {
    super(createMessage(function, numArguments, true), cause);
  }

  public static String createMessage(
      Function function, int numArguments, boolean initialUppercase) {
    int minArity = function.argumentConstraints().minArity();
    int maxArity = function.argumentConstraints().maxArity();
    StringBuilder buffer = new StringBuilder();
    if (initialUppercase) {
      buffer.append("Invalid");
    } else {
      buffer.append("invalid");
    }
    buffer.append(" arity calling \"").append(function.name()).append("\"");
    if (maxArity == minArity) {
      buffer.append(String.format(" (expected %d but was %d)", minArity, numArguments));
    } else if (numArguments < minArity || maxArity < 0) {
      buffer.append(String.format(" (expected at least %d but was %d)", minArity, numArguments));
    } else {
      buffer.append(String.format(" (expected at most %d but was %d)", maxArity, numArguments));
    }
    return buffer.toString();
  }
}
