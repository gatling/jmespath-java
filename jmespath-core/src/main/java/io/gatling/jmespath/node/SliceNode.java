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
import io.gatling.jmespath.JmesPathType;
import java.util.ArrayList;
import java.util.List;

public class SliceNode<T> extends Node<T> {
  private final boolean absoluteStart;
  private final boolean absoluteStop;
  private final boolean absoluteStep;
  private final int start;
  private final int stop;
  private final int step;
  private final int limit;
  private final int rounding;

  public SliceNode(Adapter<T> runtime, Integer start, Integer stop, Integer step) {
    super(runtime);
    this.absoluteStart = (start != null);
    this.absoluteStop = (stop != null);
    this.absoluteStep = (step != null);
    this.step = (step == null) ? 1 : step;
    this.rounding = (this.step < 0) ? (this.step + 1) : (this.step - 1);
    this.limit = (this.step < 0) ? -1 : 0;
    this.start = (start == null) ? this.limit : start;
    this.stop = (stop == null) ? ((this.step < 0) ? Integer.MIN_VALUE : Integer.MAX_VALUE) : stop;
  }

  @Override
  public T search(T input) {
    if (runtime.typeOf(input) != JmesPathType.ARRAY) {
      return runtime.createNull();
    }
    List<T> elements = runtime.toList(input);
    int begin =
        (start < 0)
            ? Math.max(elements.size() + start, limit)
            : Math.min(start, elements.size() + limit);
    int end =
        (stop < 0) ? Math.max(elements.size() + stop, limit) : Math.min(stop, elements.size());
    // computed with longs because end - begin + rounding overflows an int for large steps
    int steps = (int) Math.max(0L, ((long) end - begin + rounding) / step);
    List<T> output = new ArrayList<>(steps);
    for (int i = 0, offset = begin; i < steps; i++, offset += step) {
      output.add(elements.get(offset));
    }
    return runtime.createArray(output);
  }

  @Override
  protected String internalToString() {
    return String.format(
        "%s, %s, %s",
        absoluteStart ? start : null, absoluteStop ? stop : null, absoluteStep ? step : null);
  }

  @Override
  protected boolean internalEquals(Object o) {
    SliceNode<?> other = (SliceNode<?>) o;
    return start == other.start && stop == other.stop && step == other.step;
  }

  @Override
  protected int internalHashCode() {
    int h = 1;
    h = h * 31 + start;
    h = h * 31 + stop;
    h = h * 31 + step;
    return h;
  }
}
