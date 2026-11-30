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

/**
 * Helper base class for functions that perform operations on a single numerical
 * argument, like calculating the absolute value, rounding, etc.
 */
public abstract class MathFunction extends BaseFunction {
  public MathFunction() {
    super(ArgumentConstraints.typeOf(JmesPathType.NUMBER));
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T value = arguments.get(0).value();
    return performMathOperation(runtime, runtime.toNumber(value));
  }

  /**
   * Performs the operation on the number and creates the result.
   * <p>
   * The default implementation calls {@link #performMathOperation(double)}
   * and always produces a floating point number. Subclasses can override this
   * method to produce integers, for example when the argument is an integer.
   */
  protected <T> T performMathOperation(Adapter<T> runtime, Number n) {
    return runtime.createNumber(performMathOperation(n.doubleValue()));
  }

  /**
   * Creates an integer from a double that has no fractional part, or a
   * floating point number when the value doesn't fit in a long.
   */
  protected static <T> T createIntegralNumber(Adapter<T> runtime, double d) {
    return NumberHelper.fitsInLong(d) ? runtime.createNumber((long) d) : runtime.createNumber(d);
  }

  /**
   * Subclasses implement this method.
   */
  protected abstract double performMathOperation(double n);
}
