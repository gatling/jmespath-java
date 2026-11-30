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

public class AndNode<T> extends OperatorNode<T> {
  public AndNode(Adapter<T> adapter, Expression<T> left, Expression<T> right) {
    super(adapter, left, right);
  }

  @Override
  public T search(T input) {
    T leftResult = operand(0).search(input);
    if (runtime.isTruthy(leftResult)) {
      return operand(1).search(input);
    } else {
      return leftResult;
    }
  }
}
