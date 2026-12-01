/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.jackson;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import io.gatling.jmespath.BaseRuntime;
import io.gatling.jmespath.JmesPathType;
import io.gatling.jmespath.RuntimeConfiguration;
import java.io.IOException;
import java.math.BigInteger;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class JacksonRuntime extends BaseRuntime<JsonNode> {
  private final ObjectMapper jsonParser;

  public JacksonRuntime() {
    this(RuntimeConfiguration.defaultConfiguration());
  }

  public JacksonRuntime(RuntimeConfiguration configuration) {
    this(configuration, new ObjectMapper());
  }

  public JacksonRuntime(RuntimeConfiguration configuration, ObjectMapper jsonParser) {
    super(configuration);
    this.jsonParser = jsonParser;
  }

  @Override
  public JsonNode parseString(String string) {
    try {
      return jsonParser.readTree(string);
    } catch (IOException ioe) {
      throw new IllegalStateException(ioe);
    }
  }

  private static class ArrayNodeListWrapper extends AbstractList<JsonNode> {
    private final ArrayNode array;

    ArrayNodeListWrapper(ArrayNode array) {
      this.array = array;
    }

    @Override
    public JsonNode get(int index) {
      return array.get(index);
    }

    @Override
    public int size() {
      return array.size();
    }
  }

  /**
   * Compares numbers that fit in a long, or are both doubles or floats, without boxing them, and
   * objects field by field without creating a node for each field name. Everything else is
   * delegated to {@link BaseRuntime#compare}, which gives the same results.
   */
  @Override
  public int compare(JsonNode value1, JsonNode value2) {
    value1 = resolve(value1);
    value2 = resolve(value2);
    if (value1.isNumber() && value2.isNumber()) {
      if (fitsInLong(value1) && fitsInLong(value2)) {
        return Long.compare(value1.longValue(), value2.longValue());
      } else if (isBinaryFloatingPoint(value1) && isBinaryFloatingPoint(value2)) {
        return Double.compare(value1.doubleValue(), value2.doubleValue());
      }
    } else if (value1.isObject() && value2.isObject()) {
      return objectsEqual(value1, value2) ? 0 : -1;
    }
    return super.compare(value1, value2);
  }

  private static boolean fitsInLong(JsonNode number) {
    return number.isIntegralNumber() && number.canConvertToLong();
  }

  private static boolean isBinaryFloatingPoint(JsonNode number) {
    return number.isDouble() || number.isFloat();
  }

  private boolean objectsEqual(JsonNode object1, JsonNode object2) {
    if (object1.size() != object2.size()) {
      return false;
    }
    Iterator<Map.Entry<String, JsonNode>> fields = object1.fields();
    while (fields.hasNext()) {
      Map.Entry<String, JsonNode> field = fields.next();
      JsonNode otherValue = object2.get(field.getKey());
      if (otherValue == null || compare(field.getValue(), otherValue) != 0) {
        return false;
      }
    }
    return true;
  }

  @Override
  public List<JsonNode> toList(JsonNode value) {
    value = resolve(value);
    if (value.isArray()) {
      return new ArrayNodeListWrapper((ArrayNode) value);
    } else if (value.isObject()) {
      List<JsonNode> elements = new ArrayList<>(value.size());
      for (JsonNode element : value) {
        elements.add(element);
      }
      return elements;
    } else {
      return Collections.emptyList();
    }
  }

  @Override
  public int size(JsonNode value) {
    value = resolve(value);
    return (value.isArray() || value.isObject()) ? value.size() : 0;
  }

  @Override
  public String toString(JsonNode str) {
    str = resolve(str);
    if (str.isTextual() || str.isBinary()) {
      return str.asText();
    } else if (str.isPojo()) {
      return "{}";
    } else {
      return str.toString();
    }
  }

  @Override
  public Number toNumber(JsonNode n) {
    return resolve(n).numberValue();
  }

  @Override
  public boolean isTruthy(JsonNode value) {
    value = resolve(value);
    switch (value.getNodeType()) {
      case ARRAY:
      case OBJECT:
      case POJO:
        return !value.isEmpty();
      case BINARY:
      case STRING:
        return !value.asText().isEmpty();
      case BOOLEAN:
        return value.booleanValue();
      case MISSING:
      case NULL:
        return false;
      case NUMBER:
        return true;
      default:
        throw new IllegalStateException(
            String.format("Unknown node type encountered: %s", value.getNodeType()));
    }
  }

  @Override
  public JmesPathType typeOf(JsonNode value) {
    switch (resolve(value).getNodeType()) {
      case ARRAY:
        return JmesPathType.ARRAY;
      case OBJECT:
      case POJO:
        return JmesPathType.OBJECT;
      case BINARY:
      case STRING:
        return JmesPathType.STRING;
      case BOOLEAN:
        return JmesPathType.BOOLEAN;
      case MISSING:
      case NULL:
        return JmesPathType.NULL;
      case NUMBER:
        return JmesPathType.NUMBER;
      default:
        throw new IllegalStateException(
            String.format("Unknown node type encountered: %s", value.getNodeType()));
    }
  }

  @Override
  public JsonNode getProperty(JsonNode value, JsonNode name) {
    return nodeOrNullNode(resolve(value).get(name.textValue()));
  }

  @Override
  public Collection<JsonNode> getPropertyNames(JsonNode value) {
    value = resolve(value);
    if (value.isObject()) {
      List<JsonNode> names = new ArrayList<>(value.size());
      Iterator<String> fieldNames = value.fieldNames();
      while (fieldNames.hasNext()) {
        names.add(createString(fieldNames.next()));
      }
      return names;
    } else {
      return Collections.emptyList();
    }
  }

  @Override
  public JsonNode createNull() {
    return nodeOrNullNode(null);
  }

  @Override
  public JsonNode createArray(Collection<JsonNode> elements) {
    ArrayNode array = JsonNodeFactory.instance.arrayNode(elements.size());
    array.addAll(elements);
    return array;
  }

  @Override
  public JsonNode createString(String str) {
    return JsonNodeFactory.instance.textNode(str);
  }

  @Override
  public JsonNode createBoolean(boolean b) {
    return JsonNodeFactory.instance.booleanNode(b);
  }

  @Override
  public JsonNode createObject(Map<JsonNode, JsonNode> obj) {
    ObjectNode object = new ObjectNode(JsonNodeFactory.instance);
    for (Map.Entry<JsonNode, JsonNode> entry : obj.entrySet()) {
      object.set(entry.getKey().textValue(), entry.getValue());
    }
    return object;
  }

  @Override
  public JsonNode createNumber(double n) {
    return JsonNodeFactory.instance.numberNode(n);
  }

  @Override
  public JsonNode createNumber(long n) {
    return JsonNodeFactory.instance.numberNode(n);
  }

  @Override
  public JsonNode createNumber(BigInteger n) {
    return n.bitLength() < 64
        ? JsonNodeFactory.instance.numberNode(n.longValue())
        : JsonNodeFactory.instance.numberNode(n);
  }

  /**
   * Converts a {@link POJONode} to the JSON tree of the object it wraps, so that its type,
   * properties and elements are those it would have once serialized. Other nodes are returned as
   * is.
   *
   * <p>The object is serialized again on each read, as caching its tree would need shared mutable
   * state. When the {@link ObjectMapper} can't serialize it, or serializes it as an embedded
   * object, the {@link POJONode} is returned as is and reads as an empty object.
   */
  private JsonNode resolve(JsonNode value) {
    if (value.isPojo()) {
      try {
        return nodeOrNullNode(jsonParser.valueToTree(((POJONode) value).getPojo()));
      } catch (IllegalArgumentException e) {
        return value;
      }
    } else {
      return value;
    }
  }

  private JsonNode nodeOrNullNode(JsonNode node) {
    if (node == null) {
      return JsonNodeFactory.instance.nullNode();
    } else {
      return node;
    }
  }
}
