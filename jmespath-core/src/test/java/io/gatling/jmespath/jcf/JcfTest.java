package io.gatling.jmespath.jcf;

import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import io.gatling.jmespath.Expression;
import io.gatling.jmespath.JmesPathRuntimeTest;
import io.gatling.jmespath.RuntimeConfiguration;
import io.gatling.jmespath.Adapter;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class JcfTest extends JmesPathRuntimeTest<Object> {
  @Override
  protected Adapter<Object> createRuntime(RuntimeConfiguration configuration) { return new JcfRuntime(configuration); }

  @Test
  public void toListReturnsAListWhenGivenAnotherTypeOfCollection() {
    List<Object> list = runtime().toList(Collections.singleton(parse("1")));
    assertThat(list, is(Collections.singletonList(parse("1"))));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void mutatingTheResultOfALiteralDoesNotChangeTheExpression() {
    Expression<Object> expression = runtime().compile("`{\"a\":[1]}`");
    Map<Object, Object> first = (Map<Object, Object>) expression.search(parse("{}"));
    first.put("b", 2L);
    ((List<Object>) first.get("a")).add(3L);
    assertThat(expression.search(parse("{}")), is(parse("{\"a\":[1]}")));
  }
}
