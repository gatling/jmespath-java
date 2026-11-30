package io.gatling.jmespath.function;

import java.util.List;

import io.gatling.jmespath.Adapter;

public class TypeFunction extends BaseFunction {
  public TypeFunction() {
    super(ArgumentConstraints.anyValue());
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    return runtime.createString(runtime.typeOf(arguments.get(0).value()).toString());
  }
}
