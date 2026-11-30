/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

@SuppressWarnings("serial")
public class ArgumentTypeException extends FunctionCallException {
  public ArgumentTypeException(Function function, String expectedType, String actualType) {
    this(function, expectedType, actualType, null);
  }

  public ArgumentTypeException(
      Function function, String expectedType, String actualType, Throwable cause) {
    super(
        String.format(
            "Invalid argument type calling \"%s\": expected %s but was %s",
            function.name(), expectedType, actualType),
        cause);
  }
}
