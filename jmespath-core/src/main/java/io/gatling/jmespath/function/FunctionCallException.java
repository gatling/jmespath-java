/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import io.gatling.jmespath.JmesPathException;

/** Base class of exceptions thrown when functions are called */
@SuppressWarnings("serial")
public class FunctionCallException extends JmesPathException {
  public FunctionCallException(String message) {
    super(message);
  }

  public FunctionCallException(String message, Throwable cause) {
    super(message, cause);
  }
}
