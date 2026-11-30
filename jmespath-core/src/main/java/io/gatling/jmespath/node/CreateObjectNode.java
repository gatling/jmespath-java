/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.node;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.Expression;
import io.gatling.jmespath.JmesPathType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CreateObjectNode<T> extends Node<T> {
  private final List<Entry<T>> entries;

  /** The keys of the entries, created once rather than on each evaluation. */
  private final List<T> keys;

  public static class Entry<U> {
    private final String key;
    private final Expression<U> value;

    public Entry(String key, Expression<U> value) {
      this.key = key;
      this.value = value;
    }

    protected String key() {
      return key;
    }

    protected Expression<U> value() {
      return value;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof Entry)) {
        return false;
      }
      Entry<?> other = (Entry<?>) o;
      return key().equals(other.key()) && value().equals(other.value());
    }

    @Override
    public int hashCode() {
      int h = 1;
      h = h * 31 + key.hashCode();
      h = h * 31 + value.hashCode();
      return h;
    }
  }

  public CreateObjectNode(Adapter<T> runtime, List<Entry<T>> entries) {
    super(runtime);
    this.entries = entries;
    this.keys = new ArrayList<>(entries.size());
    for (Entry<T> entry : entries) {
      keys.add(runtime.createString(entry.key()));
    }
  }

  @Override
  public T search(T input) {
    if (runtime.typeOf(input) == JmesPathType.NULL) {
      return input;
    } else {
      Map<T, T> object = new LinkedHashMap<>();
      for (int i = 0; i < entries.size(); i++) {
        object.put(keys.get(i), entries.get(i).value().search(input));
      }
      return runtime.createObject(object);
    }
  }

  @Override
  protected String internalToString() {
    if (entries.isEmpty()) {
      return "{}";
    }
    StringBuilder str = new StringBuilder("{");
    for (Entry<T> entry : entries) {
      str.append(entry.key()).append('=').append(entry.value()).append(", ");
    }
    str.setLength(str.length() - 2);
    return str.append('}').toString();
  }

  @Override
  protected boolean internalEquals(Object o) {
    CreateObjectNode<?> other = (CreateObjectNode<?>) o;
    return entries.equals(other.entries);
  }

  @Override
  protected int internalHashCode() {
    int h = 1;
    for (Entry<T> entry : entries) {
      h = h * 31 + entry.hashCode();
    }
    return h;
  }
}
