package io.gatling.jmespath.function;

import io.gatling.jmespath.JmesPathException;

@SuppressWarnings("serial")
public class FunctionConfigurationException extends JmesPathException {
  public FunctionConfigurationException(String message) {
    super(message);
  }
}
