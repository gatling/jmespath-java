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
import io.gatling.jmespath.util.NumberHelper;

public class SumFunction extends ArrayMathFunction {
  public SumFunction() {
    super(ArgumentConstraints.typeOf(JmesPathType.NUMBER));
  }

  /**
   * Sums integers exactly as long as all values are integers and the sum
   * fits in a long, and falls back to a floating point sum otherwise.
   */
  @Override
  protected <T> T performMathOperation(Adapter<T> runtime, List<T> values) {
    boolean integral = true;
    long longSum = 0;
    double doubleSum = 0;
    for (T value : values) {
      Number n = runtime.toNumber(value);
      doubleSum += n.doubleValue();
      if (integral) {
        if (NumberHelper.isIntegral(n)) {
          try {
            longSum = Math.addExact(longSum, n.longValue());
          } catch (ArithmeticException ae) {
            integral = false;
          }
        } else {
          integral = false;
        }
      }
    }
    return integral ? runtime.createNumber(longSum) : runtime.createNumber(doubleSum);
  }
}
