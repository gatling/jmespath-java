/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import java.util.List;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class ContainsFunction extends BaseFunction {
  public ContainsFunction() {
    super(
      ArgumentConstraints.typeOf(JmesPathType.ARRAY, JmesPathType.STRING),
      ArgumentConstraints.anyValue()
    );
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T haystack = arguments.get(0).value();
    T needle = arguments.get(1).value();
    JmesPathType haystackType = runtime.typeOf(haystack);
    if (haystackType == JmesPathType.ARRAY) {
      for (T element : runtime.toList(haystack)) {
        if (runtime.compare(element, needle) == 0) {
          return runtime.createBoolean(true);
        }
      }
      return runtime.createBoolean(false);
    } else if (runtime.typeOf(needle) == JmesPathType.STRING) {
      return runtime.createBoolean(runtime.toString(haystack).contains(runtime.toString(needle)));
    } else {
      return runtime.createBoolean(false);
    }
  }
}
