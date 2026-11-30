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

public class NegateNode<T> extends Node<T> {
  private final Expression<T> negated;

  public NegateNode(Adapter<T> runtime, Expression<T> negated) {
    super(runtime);
    this.negated = negated;
  }

  @Override
  public T search(T input) {
    return runtime.createBoolean(!runtime.isTruthy(negated.search(input)));
  }

  @Override
  protected boolean internalEquals(Object o) {
    NegateNode<?> other = (NegateNode<?>) o;
    return negated.equals(other.negated);
  }

  @Override
  protected String internalToString() {
    return negated.toString();
  }

  @Override
  protected int internalHashCode() {
    return 17 + 31 * negated.hashCode();
  }
}
