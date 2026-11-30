/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.node;

import io.gatling.jmespath.Adapter;

public class StringNode<T> extends Node<T> {
  private final String rawString;
  private final T string;

  public StringNode(Adapter<T> runtime, String rawString) {
    super(runtime);
    this.rawString = rawString;
    this.string = runtime.createString(rawString);
  }

  @Override
  public T search(T input) {
    return string;
  }

  @Override
  protected String internalToString() {
    return rawString;
  }

  @Override
  protected boolean internalEquals(Object o) {
    StringNode<?> other = (StringNode<?>) o;
    return rawString.equals(other.rawString);
  }

  @Override
  protected int internalHashCode() {
    return rawString.hashCode();
  }
}
