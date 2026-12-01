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

public class FloorFunction extends MathFunction {
  @Override
  protected <T> T performMathOperation(Adapter<T> runtime, Number n) {
    if (NumberHelper.isIntegral(n)) {
      return runtime.createNumber(n.longValue());
    } else if (n instanceof BigInteger) {
      return runtime.createNumber((BigInteger) n);
    } else {
      return createIntegralNumber(runtime, performMathOperation(n.doubleValue()));
    }
  }

  @Override
  protected double performMathOperation(double n) {
    return Math.floor(n);
  }
}
