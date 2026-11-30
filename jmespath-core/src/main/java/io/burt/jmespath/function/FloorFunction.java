package io.burt.jmespath.function;

import io.burt.jmespath.Adapter;
import io.burt.jmespath.util.NumberHelper;

public class FloorFunction extends MathFunction {
  @Override
  protected <T> T performMathOperation(Adapter<T> runtime, Number n) {
    if (NumberHelper.isIntegral(n)) {
      return runtime.createNumber(n.longValue());
    } else {
      return createIntegralNumber(runtime, performMathOperation(n.doubleValue()));
    }
  }

  @Override
  protected double performMathOperation(double n) {
    return Math.floor(n);
  }
}
