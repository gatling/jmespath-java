/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.node;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class FlattenObjectNode<T> extends Node<T> {
  public FlattenObjectNode(Adapter<T> runtime) {
    super(runtime);
  }

  @Override
  public T search(T input) {
    if (runtime.typeOf(input) == JmesPathType.OBJECT) {
      return runtime.createArray(runtime.toList(input));
    } else {
      return runtime.createNull();
    }
  }

  @Override
  protected boolean internalEquals(Object o) {
    return true;
  }

  @Override
  protected int internalHashCode() {
    return 19;
  }
}
