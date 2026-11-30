/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.node;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class JsonLiteralNode<T> extends Node<T> {
  private final String rawValue;
  private final T value;
  private final boolean container;

  public JsonLiteralNode(Adapter<T> runtime, String rawValue) {
    super(runtime);
    this.rawValue = rawValue;
    this.value = runtime.parseString(rawValue);
    JmesPathType type = runtime.typeOf(value);
    this.container = type == JmesPathType.ARRAY || type == JmesPathType.OBJECT;
  }

  /**
   * Returns the literal's value. Arrays and objects are copied on each call,
   * since runtimes may represent them with mutable structures, and a caller
   * modifying a result must not change the compiled expression.
   */
  @Override
  public T search(T input) {
    return container ? deepCopy(value) : value;
  }

  private T deepCopy(T node) {
    switch (runtime.typeOf(node)) {
      case ARRAY:
        List<T> elements = runtime.toList(node);
        List<T> elementCopies = new ArrayList<>(elements.size());
        for (T element : elements) {
          elementCopies.add(deepCopy(element));
        }
        return runtime.createArray(elementCopies);
      case OBJECT:
        Map<T, T> entryCopies = new LinkedHashMap<>();
        for (T key : runtime.getPropertyNames(node)) {
          entryCopies.put(key, deepCopy(runtime.getProperty(node, key)));
        }
        return runtime.createObject(entryCopies);
      default:
        return node;
    }
  }

  @Override
  protected String internalToString() {
    return rawValue;
  }

  @Override
  protected boolean internalEquals(Object o) {
    JsonLiteralNode<?> other = (JsonLiteralNode<?>) o;
    return rawValue.equals(other.rawValue);
  }

  @Override
  protected int internalHashCode() {
    return rawValue.hashCode();
  }
}
