/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;
import io.gatling.jmespath.util.NumberHelper;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ToNumberFunction extends BaseFunction {
  /** The JSON number grammar, as required by the JMESPath specification. */
  private static final Pattern JSON_NUMBER =
      Pattern.compile("-?(?:0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");

  public ToNumberFunction() {
    super(ArgumentConstraints.anyValue());
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T subject = arguments.get(0).value();
    JmesPathType subjectType = runtime.typeOf(subject);
    if (subjectType == JmesPathType.NUMBER) {
      return subject;
    } else if (subjectType == JmesPathType.STRING) {
      return parseNumber(runtime, runtime.toString(subject));
    } else {
      return runtime.createNull();
    }
  }

  private <T> T parseNumber(Adapter<T> runtime, String str) {
    Matcher matcher = JSON_NUMBER.matcher(str);
    if (!matcher.matches()) {
      return runtime.createNull();
    }
    boolean integer = matcher.group(1) == null && matcher.group(2) == null;
    if (integer) {
      try {
        return runtime.createNumber(Long.parseLong(str));
      } catch (NumberFormatException nfe) {
        // too large for a long, fall back to a double
      }
    }
    double d = Double.parseDouble(str);
    if (Double.isInfinite(d)) {
      return runtime.createNull();
    } else if (NumberHelper.fitsInLong(d)) {
      return runtime.createNumber((long) d);
    } else {
      return runtime.createNumber(d);
    }
  }
}
