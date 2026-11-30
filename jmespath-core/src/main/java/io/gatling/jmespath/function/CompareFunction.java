/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import java.util.List;
import java.util.Iterator;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

/**
 * Helper base class for comparison functions like max and min.
 */
public abstract class CompareFunction extends ArrayMathFunction {
  public CompareFunction() {
    super(ArgumentConstraints.typeOf(JmesPathType.NUMBER, JmesPathType.STRING));
  }

  /**
   * Subclasses override this method to decide whether the greatest or least
   * element sorts first.
   */
  protected abstract boolean sortsBefore(int compareResult);

  @Override
  protected <T> T performMathOperation(Adapter<T> runtime, List<T> values) {
    if (values.isEmpty()) {
      return runtime.createNull();
    } else {
      Iterator<T> vs = values.iterator();
      T result = vs.next();
      while (vs.hasNext()) {
        T candidate = vs.next();
        if (sortsBefore(runtime.compare(candidate, result))) {
          result = candidate;
        }
      }
      return result;
    }
  }
}
