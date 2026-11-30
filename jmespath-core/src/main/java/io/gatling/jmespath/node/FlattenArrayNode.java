package io.gatling.jmespath.node;

import java.util.ArrayList;
import java.util.List;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class FlattenArrayNode<T> extends Node<T> {
  public FlattenArrayNode(Adapter<T> runtime) {
    super(runtime);
  }

  @Override
  public T search(T input) {
    if (runtime.typeOf(input) == JmesPathType.ARRAY) {
      List<T> elements = runtime.toList(input);
      List<T> flattened = new ArrayList<>(elements.size());
      for (T element : elements) {
        if (runtime.typeOf(element) == JmesPathType.ARRAY) {
          flattened.addAll(runtime.toList(element));
        } else {
          flattened.add(element);
        }
      }
      return runtime.createArray(flattened);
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
