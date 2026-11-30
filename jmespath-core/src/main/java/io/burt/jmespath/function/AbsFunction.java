package io.burt.jmespath.function;

import io.burt.jmespath.Adapter;
import io.burt.jmespath.util.NumberHelper;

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
