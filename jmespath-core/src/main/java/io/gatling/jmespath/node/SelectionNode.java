package io.gatling.jmespath.node;

import java.util.ArrayList;
import java.util.List;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.Expression;
import io.gatling.jmespath.JmesPathType;

public class SelectionNode<T> extends Node<T> {
  private final Expression<T> test;

  public SelectionNode(Adapter<T> runtime, Expression<T> test) {
    super(runtime);
    this.test = test;
  }

  @Override
  public T search(T input) {
    if (runtime.typeOf(input) == JmesPathType.ARRAY) {
      List<T> elements = runtime.toList(input);
      List<T> selectedElements = new ArrayList<>(elements.size());
      for (T element : elements) {
        T testResult = test.search(element);
        if (runtime.isTruthy(testResult)) {
          selectedElements.add(element);
        }
      }
      return runtime.createArray(selectedElements);
    } else {
      return runtime.createNull();
    }
  }

  @Override
  protected String internalToString() {
    return test.toString();
  }

  @Override
  protected boolean internalEquals(Object o) {
    SelectionNode<?> other = (SelectionNode<?>) o;
    return test.equals(other.test);
  }

  @Override
  protected int internalHashCode() {
    return test.hashCode();
  }
}
