/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.parser;

public class ParseError {
  private final String message;
  private final int position;

  public ParseError(String message, int position) {
    this.message = message;
    this.position = position;
  }

  public String message() {
    return message;
  }

  public int position() {
    return position;
  }
}
