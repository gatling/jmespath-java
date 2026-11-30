package io.gatling.jmespath.function;

import java.util.List;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class NotNullFunction extends BaseFunction {
  public NotNullFunction() {
    super(ArgumentConstraints.listOf(1, Integer.MAX_VALUE, ArgumentConstraints.anyValue()));
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    for (FunctionArgument<T> argument : arguments) {
      if (runtime.typeOf(argument.value()) != JmesPathType.NULL) {
        return argument.value();
      }
    }
    return runtime.createNull();
  }
}
