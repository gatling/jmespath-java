/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReverseFunction extends BaseFunction {
  public ReverseFunction() {
    super(ArgumentConstraints.typeOf(JmesPathType.ARRAY, JmesPathType.STRING));
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T subject = arguments.get(0).value();
    JmesPathType subjectType = runtime.typeOf(subject);
    if (subjectType == JmesPathType.ARRAY) {
      List<T> elements = new ArrayList<>(runtime.toList(subject));
      Collections.reverse(elements);
      return runtime.createArray(elements);
    } else {
      return runtime.createString(
          new StringBuilder(runtime.toString(subject)).reverse().toString());
    }
  }
}
