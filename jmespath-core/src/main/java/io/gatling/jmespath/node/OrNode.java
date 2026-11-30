/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.node;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.Expression;

public class OrNode<T> extends OperatorNode<T> {
  public OrNode(Adapter<T> runtime, Expression<T> left, Expression<T> right) {
    super(runtime, left, right);
  }

  @Override
  public T search(T input) {
    T leftResult = operand(0).search(input);
    if (runtime.isTruthy(leftResult)) {
      return leftResult;
    } else {
      return operand(1).search(input);
    }
  }
}
