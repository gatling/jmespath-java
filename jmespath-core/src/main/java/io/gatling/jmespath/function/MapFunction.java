/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import java.util.List;
import java.util.ArrayList;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.Expression;

public class MapFunction extends BaseFunction {
  public MapFunction() {
    super(
      ArgumentConstraints.expression(),
      ArgumentConstraints.arrayOf(ArgumentConstraints.anyValue())
    );
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    Expression<T> expression = arguments.get(0).expression();
    T array = arguments.get(1).value();
    List<T> elements = runtime.toList(array);
    List<T> result = new ArrayList<>(elements.size());
    for (T element : elements) {
      result.add(expression.search(element));
    }
    return runtime.createArray(result);
  }
}
