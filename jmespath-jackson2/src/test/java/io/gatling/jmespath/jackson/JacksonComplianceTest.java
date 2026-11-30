package io.gatling.jmespath.jackson;

import com.fasterxml.jackson.databind.JsonNode;

import io.gatling.jmespath.JmesPathComplianceTest;
import io.gatling.jmespath.Adapter;

public class JacksonComplianceTest extends JmesPathComplianceTest<JsonNode> {
  private final Adapter<JsonNode> runtime = new JacksonRuntime();

  @Override
  protected Adapter<JsonNode> runtime() { return runtime; }
}
