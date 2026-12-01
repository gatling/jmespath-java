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
import java.math.BigInteger;
import java.util.Iterator;
import java.util.List;

public class SumFunction extends ArrayMathFunction {
  public SumFunction() {
    super(ArgumentConstraints.typeOf(JmesPathType.NUMBER));
  }

  /**
   * Sums integers exactly, with longs as long as the sum fits in one and with a {@link BigInteger}
   * afterwards, and falls back to a floating point sum as soon as a value isn't an integer.
   */
  @Override
  protected <T> T performMathOperation(Adapter<T> runtime, List<T> values) {
    long longSum = 0;
    double doubleSum = 0;
    Iterator<T> it = values.iterator();
    while (it.hasNext()) {
      Number n = runtime.toNumber(it.next());
      doubleSum += n.doubleValue();
      if (NumberHelper.isIntegral(n)) {
        try {
          longSum = Math.addExact(longSum, n.longValue());
        } catch (ArithmeticException ae) {
          BigInteger sum = BigInteger.valueOf(longSum).add(BigInteger.valueOf(n.longValue()));
          return sumBigIntegers(runtime, it, sum, doubleSum);
        }
      } else if (n instanceof BigInteger) {
        BigInteger sum = BigInteger.valueOf(longSum).add((BigInteger) n);
        return sumBigIntegers(runtime, it, sum, doubleSum);
      } else {
        return sumDoubles(runtime, it, doubleSum);
      }
    }
    return runtime.createNumber(longSum);
  }

  private static <T> T sumBigIntegers(
      Adapter<T> runtime, Iterator<T> it, BigInteger bigSum, double doubleSum) {
    while (it.hasNext()) {
      Number n = runtime.toNumber(it.next());
      doubleSum += n.doubleValue();
      if (NumberHelper.isIntegral(n)) {
        bigSum = bigSum.add(BigInteger.valueOf(n.longValue()));
      } else if (n instanceof BigInteger) {
        bigSum = bigSum.add((BigInteger) n);
      } else {
        return sumDoubles(runtime, it, doubleSum);
      }
    }
    return runtime.createNumber(bigSum);
  }

  private static <T> T sumDoubles(Adapter<T> runtime, Iterator<T> it, double doubleSum) {
    while (it.hasNext()) {
      doubleSum += runtime.toNumber(it.next()).doubleValue();
    }
    return runtime.createNumber(doubleSum);
  }
}
