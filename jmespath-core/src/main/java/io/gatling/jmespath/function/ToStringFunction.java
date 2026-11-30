package io.gatling.jmespath.function;

import java.util.List;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class ToStringFunction extends BaseFunction {
  public ToStringFunction() {
    super(ArgumentConstraints.anyValue());
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T subject = arguments.get(0).value();
    if (runtime.typeOf(subject) == JmesPathType.STRING) {
      return subject;
    } else {
      return runtime.createString(runtime.toString(subject));
    }
  }
}
