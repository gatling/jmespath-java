package io.gatling.jmespath.jcf;

import io.gatling.jmespath.JmesPathComplianceTest;
import io.gatling.jmespath.Adapter;

public class JcfComplianceTest extends JmesPathComplianceTest<Object> {
  private final Adapter<Object> runtime = new JcfRuntime();

  @Override
  protected Adapter<Object> runtime() { return runtime; }
}
