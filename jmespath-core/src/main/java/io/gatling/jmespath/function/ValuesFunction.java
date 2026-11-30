package io.gatling.jmespath.function;

import java.util.List;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;

public class ValuesFunction extends BaseFunction {
  public ValuesFunction() {
    super(ArgumentConstraints.typeOf(JmesPathType.OBJECT));
  }

  @Override
  protected <T> T callFunction(Adapter<T> runtime, List<FunctionArgument<T>> arguments) {
    return runtime.createArray(runtime.toList(arguments.get(0).value()));
  }
}
