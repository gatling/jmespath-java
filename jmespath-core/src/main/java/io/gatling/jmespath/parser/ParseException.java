/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.parser;

import io.gatling.jmespath.JmesPathException;
import java.util.Iterator;

@SuppressWarnings("serial")
public class ParseException extends JmesPathException implements Iterable<ParseError> {
  private final Iterable<ParseError> errors;

  public ParseException(String query, Iterable<ParseError> errors) {
    super(String.format("Unable to compile expression \"%s\": %s", query, joinMessages(errors)));
    this.errors = errors;
  }

  private static String joinMessages(Iterable<ParseError> errors) {
    StringBuilder s = new StringBuilder();
    for (ParseError e : errors) {
      s.append(String.format("%s at position %d, ", e.message(), e.position()));
    }
    s.setLength(s.length() - 2);
    return s.toString();
  }

  @Override
  public Iterator<ParseError> iterator() {
    return errors.iterator();
  }
}
