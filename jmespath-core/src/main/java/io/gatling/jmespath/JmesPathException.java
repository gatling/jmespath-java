/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath;

@SuppressWarnings("serial")
public class JmesPathException extends RuntimeException {
  public JmesPathException(String message) {
    super(message);
  }

  public JmesPathException(String message, Throwable cause) {
    super(message, cause);
  }
}
