/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class SortFunction extends BaseFunction {
  public SortFunction() {
    super(
      ArgumentConstraints.arrayOf(
        ArgumentConstraints.typeOf(JmesPathType.NUMBER, JmesPathType.STRING)
      )
    );
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    List<T> elements = new ArrayList<>(runtime.toList(arguments.get(0).value()));
    Collections.sort(elements, runtime);
    return runtime.createArray(elements);
  }
}
