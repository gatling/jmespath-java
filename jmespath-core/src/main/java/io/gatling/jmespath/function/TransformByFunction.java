/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.Expression;
import io.gatling.jmespath.JmesPathType;
import java.util.Iterator;
import java.util.List;

/** Helper base class for higher order comparison functions like sort_by, max_by and min_by. */
public abstract class TransformByFunction extends BaseFunction {
  public TransformByFunction() {
    super(
        ArgumentConstraints.arrayOf(ArgumentConstraints.typeOf(JmesPathType.OBJECT)),
        ArgumentConstraints.expression());
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    List<T> elementsList = runtime.toList(arguments.get(0).value());
    Iterator<T> elements = elementsList.iterator();
    Expression<T> expression = arguments.get(1).expression();
    if (elements.hasNext()) {
      T element = elements.next();
      T elementValue = expression.search(element);
      JmesPathType elementValueType = runtime.typeOf(elementValue);
      boolean expectNumbers = true;
      if (elementValueType == JmesPathType.STRING) {
        expectNumbers = false;
      } else if (elementValueType != JmesPathType.NUMBER) {
        return runtime.handleArgumentTypeError(
            this, "number or string", elementValueType.toString());
      }
      Aggregator<T> aggregator =
          createAggregator(runtime, elementsList.size(), element, elementValue);
      while (elements.hasNext()) {
        T candidate = elements.next();
        T candidateValue = expression.search(candidate);
        if (checkType(runtime, candidateValue, expectNumbers)) {
          aggregator.aggregate(candidate, candidateValue);
        } else {
          return runtime.handleArgumentTypeError(
              this, expectNumbers ? "number" : "string", runtime.typeOf(candidateValue).toString());
        }
      }
      return aggregator.result();
    } else {
      return createNullValue(runtime);
    }
  }

  protected abstract <T> Aggregator<T> createAggregator(
      Adapter<T> runtime, int elementCount, T element, T elementValue);

  protected abstract <T> T createNullValue(Adapter<T> runtime);

  public abstract static class Aggregator<V> {
    protected final Adapter<V> runtime;

    public Aggregator(Adapter<V> runtime) {
      this.runtime = runtime;
    }

    protected abstract void aggregate(V candidate, V candidateValue);

    protected abstract V result();
  }

  private <T> boolean checkType(Adapter<T> runtime, T candidateValue, boolean expectNumbers) {
    JmesPathType candidateType = runtime.typeOf(candidateValue);
    return (expectNumbers && candidateType == JmesPathType.NUMBER)
        || (!expectNumbers && candidateType == JmesPathType.STRING);
  }
}
