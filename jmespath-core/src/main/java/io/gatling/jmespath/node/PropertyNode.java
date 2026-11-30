/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.node;

import io.gatling.jmespath.Adapter;

public class PropertyNode<T> extends Node<T> {
  private final String rawPropertyName;
  private final T propertyName;

  public PropertyNode(Adapter<T> runtime, String rawPropertyName) {
    super(runtime);
    this.rawPropertyName = rawPropertyName;
    this.propertyName = runtime.createString(rawPropertyName);
  }

  @Override
  public T search(T input) {
    return runtime.getProperty(input, propertyName);
  }

  @Override
  protected String internalToString() {
    return rawPropertyName;
  }

  @Override
  protected boolean internalEquals(Object o) {
    PropertyNode<?> other = (PropertyNode<?>) o;
    return rawPropertyName.equals(other.rawPropertyName);
  }

  @Override
  protected int internalHashCode() {
    return rawPropertyName.hashCode();
  }
}
