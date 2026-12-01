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
import java.math.BigInteger;

public class AbsFunction extends MathFunction {
  @Override
  protected <T> T performMathOperation(Adapter<T> runtime, Number n) {
    if (NumberHelper.isIntegral(n)) {
      long l = n.longValue();
      return l != Long.MIN_VALUE
          ? runtime.createNumber(Math.abs(l))
          : runtime.createNumber(BigInteger.valueOf(l).negate());
    } else if (n instanceof BigInteger) {
      return runtime.createNumber(((BigInteger) n).abs());
    } else {
      return super.performMathOperation(runtime, n);
    }
  }

  @Override
  protected double performMathOperation(double n) {
    return Math.abs(n);
  }
}
