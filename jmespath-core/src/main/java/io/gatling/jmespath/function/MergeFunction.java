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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MergeFunction extends BaseFunction {
  public MergeFunction() {
    super(
        ArgumentConstraints.listOf(
            1, Integer.MAX_VALUE, ArgumentConstraints.typeOf(JmesPathType.OBJECT)));
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    Map<T, T> accumulator = new LinkedHashMap<>();
    for (FunctionArgument<T> argument : arguments) {
      T value = argument.value();
      for (T property : runtime.getPropertyNames(value)) {
        accumulator.put(property, runtime.getProperty(value, property));
      }
    }
    return runtime.createObject(accumulator);
  }
}
