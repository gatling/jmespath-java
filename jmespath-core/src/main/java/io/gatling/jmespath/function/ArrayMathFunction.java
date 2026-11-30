/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import java.util.List;

import io.gatling.jmespath.Adapter;

/**
 * Helper base class for functions that take an array and return a single value,
 * like calculating the max, min or sum.
 * <p>
 * Subclasses can operate on any type of elements, and must provide that type
 * as argument when calling <code>super</code>.
 */
public abstract class ArrayMathFunction extends BaseFunction {
  public ArrayMathFunction(ArgumentConstraint innerConstraint) {
    super(ArgumentConstraints.arrayOf(innerConstraint));
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    return performMathOperation(runtime, runtime.toList(arguments.get(0).value()));
  }

  /**
   * Subclasses implement this method.
   */
  protected abstract <T> T performMathOperation(Adapter<T> runtime, List<T> values);
}
