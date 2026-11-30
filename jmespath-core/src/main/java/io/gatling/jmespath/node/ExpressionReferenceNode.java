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

public class ExpressionReferenceNode<T> extends Node<T> {
  private final Expression<T> expression;

  public ExpressionReferenceNode(Adapter<T> runtime, Expression<T> expression) {
    super(runtime);
    this.expression = expression;
  }

  @Override
  public T search(T input) {
    return expression.search(input);
  }

  @Override
  public String toString() {
    return String.format("ExpressionReference(%s)", expression.toString());
  }

  @Override
  protected boolean internalEquals(Object o) {
    ExpressionReferenceNode<?> other = (ExpressionReferenceNode<?>) o;
    return expression.equals(other.expression);
  }

  @Override
  protected int internalHashCode() {
    return expression.hashCode();
  }
}
