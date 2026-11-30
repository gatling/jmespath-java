/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.jackson;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BinaryNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.Expression;
import io.gatling.jmespath.JmesPathRuntimeTest;
import io.gatling.jmespath.JmesPathType;
import io.gatling.jmespath.RuntimeConfiguration;
import org.junit.jupiter.api.Test;

public class JacksonTest extends JmesPathRuntimeTest<JsonNode> {
  @Override
  protected Adapter<JsonNode> createRuntime(RuntimeConfiguration configuration) {
    return new JacksonRuntime(configuration);
  }

  @Test
  public void compareIntegersTooLargeForALongWithoutLosingPrecision() {
    JsonNode input =
        parse(
            "{\"a\":12345678901234567891,\"b\":12345678901234567890,\"c\":1.2345678901234567e19}");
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

  @Test
  public void binaryNodesAreBase64Strings() {
    JsonNode input =
        runtime()
            .createObject(
                java.util.Collections.<JsonNode, JsonNode>singletonMap(
                    runtime().createString("b"), BinaryNode.valueOf(new byte[] {1, 2, 3})));
    assertThat(search("type(b)", input), is(jsonString("string")));
    assertThat(search("b && 'truthy'", input), is(jsonString("truthy")));
    assertThat(search("length(b)", input), is(jsonNumber(4)));
    assertThat(search("b == 'AQID'", input), is(jsonBoolean(true)));
    assertThat(search("to_string(b) == 'AQID'", input), is(jsonBoolean(true)));
    assertThat(runtime().isTruthy(BinaryNode.valueOf(new byte[0])), is(false));
  }

  @Test
  public void pojoNodesAreReadAsTheirJsonTree() {
    java.util.Map<String, Object> pojo = new java.util.LinkedHashMap<>();
    pojo.put("name", "Alice");
    pojo.put("tags", java.util.Arrays.asList("a", "b"));
    JsonNode input =
        runtime()
            .createObject(
                java.util.Collections.<JsonNode, JsonNode>singletonMap(
                    runtime().createString("p"), new POJONode(pojo)));
    assertThat(search("type(p)", input), is(jsonString("object")));
    assertThat(search("length(p)", input), is(jsonNumber(2)));
    assertThat(search("p.name", input), is(jsonString("Alice")));
    assertThat(search("p.tags[1]", input), is(jsonString("b")));
    assertThat(search("keys(p)", input), is(jsonArrayOfStrings("name", "tags")));
    assertThat(
        search("p == `{\"name\":\"Alice\",\"tags\":[\"a\",\"b\"]}`", input), is(jsonBoolean(true)));
  }

  @Test
  public void pojoNodesWrappingScalarsHaveTheTypeOfTheScalar() {
    assertThat(runtime().typeOf(new POJONode("text")), is(JmesPathType.STRING));
    assertThat(runtime().typeOf(new POJONode(42)), is(JmesPathType.NUMBER));
    assertThat(runtime().typeOf(new POJONode(null)), is(JmesPathType.NULL));
    assertThat(runtime().isTruthy(new POJONode(java.util.Collections.emptyMap())), is(false));
  }
}
