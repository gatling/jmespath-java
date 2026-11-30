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
import io.gatling.jmespath.util.NumberHelper;

public class AbsFunction extends MathFunction {
  @Override
  protected <T> T performMathOperation(Adapter<T> runtime, Number n) {
    if (NumberHelper.isIntegral(n) && n.longValue() != Long.MIN_VALUE) {
      return runtime.createNumber(Math.abs(n.longValue()));
    } else {
      return super.performMathOperation(runtime, n);
    }
  }

  @Override
  protected double performMathOperation(double n) {
    return Math.abs(n);
  }
}
