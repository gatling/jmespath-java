package io.burt.jmespath.jackson;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import io.burt.jmespath.Expression;
import io.burt.jmespath.JmesPathRuntimeTest;
import io.burt.jmespath.RuntimeConfiguration;
import io.burt.jmespath.Adapter;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

public class JacksonTest extends JmesPathRuntimeTest<JsonNode> {
  @Override
  protected Adapter<JsonNode> createRuntime(RuntimeConfiguration configuration) { return new JacksonRuntime(configuration); }

  @Test
  public void compareIntegersTooLargeForALongWithoutLosingPrecision() {
    JsonNode input = parse("{\"a\":12345678901234567891,\"b\":12345678901234567890,\"c\":1.2345678901234567e19}");
    assertThat(search("a == b", input), is(jsonBoolean(false)));
    assertThat(search("a > b", input), is(jsonBoolean(true)));
    assertThat(search("b > c", input), is(jsonBoolean(true)));
  }

  @Test
  public void mutatingTheResultOfALiteralDoesNotChangeTheExpression() {
    Expression<JsonNode> expression = runtime().compile("`{\"a\":[1]}`");
    ObjectNode first = (ObjectNode) expression.search(parse("{}"));
    first.put("b", 2);
    ((ArrayNode) first.get("a")).add(3);
    assertThat(expression.search(parse("{}")), is(parse("{\"a\":[1]}")));
  }
}
