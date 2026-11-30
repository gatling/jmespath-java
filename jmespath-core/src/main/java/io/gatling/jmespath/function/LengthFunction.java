package io.gatling.jmespath.function;

import java.util.List;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class LengthFunction extends BaseFunction {
  public LengthFunction() {
    super(ArgumentConstraints.typeOf(JmesPathType.STRING, JmesPathType.ARRAY, JmesPathType.OBJECT));
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    T subject = arguments.get(0).value();
    if (runtime.typeOf(subject) == JmesPathType.STRING) {
      String str = runtime.toString(subject);
      return runtime.createNumber(str.codePointCount(0, str.length()));
    } else {
      return runtime.createNumber(runtime.size(subject));
    }
  }
}
