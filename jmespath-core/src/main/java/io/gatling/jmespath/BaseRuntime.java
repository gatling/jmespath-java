/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.gatling.jmespath.parser.ExpressionParser;
import io.gatling.jmespath.function.FunctionRegistry;
import io.gatling.jmespath.function.Function;
import io.gatling.jmespath.function.ArgumentTypeException;
import io.gatling.jmespath.node.NodeFactory;
import io.gatling.jmespath.node.StandardNodeFactory;
import io.gatling.jmespath.util.NumberHelper;

/**
 * This class can be extended instead of implementing {@link Adapter} directly,
 * in order to not have to implement a few of the methods that have non-specific
 * implementations, like {@link Adapter#functionRegistry}, {@link Adapter#typeOf}
 * or the {@link Comparable} interface. Subclasses are encouraged to override
 * these methods if they have more efficient means to perform the same job.
 */
public abstract class BaseRuntime<T> implements Adapter<T> {

  private final FunctionRegistry functionRegistry;
  private final NodeFactory<T> nodeFactory;
  private final boolean silentTypeErrors;

  /**
   * Create a new runtime with a default function registry.
   */
  public BaseRuntime() {
    this(RuntimeConfiguration.defaultConfiguration());
  }

  /**
   * Create a new runtime with configuration.
   */
  public BaseRuntime(RuntimeConfiguration configuration) {
    this.silentTypeErrors = configuration.silentTypeErrors();
    this.functionRegistry = configuration.functionRegistry();
    this.nodeFactory = new StandardNodeFactory<>(this);
  }

  @Override
  public Expression<T> compile(String expression) {
    return ExpressionParser.fromString(this, expression);
  }

  /**
   * Basic implementation of {@link Adapter#compare}.
   * <p>
   * Subclasses should override this method if they have a more efficient way to
   * compare booleans, numbers and strings than to convert them to Java types
   * using {@link Adapter#isTruthy}, {@link Adapter#toNumber},
   * {@link Adapter#toString}, etc.
   * <p>
   * This only implements {@link java.util.Comparator#compare} fully for
   * <code>null</code>, <code>number</code> and <code>string</code>, for
   * <code>boolean</code> <code>array</code> and <code>object</code> it only
   * does equality – specifically this means that it will return 0 for equal
   * booleans, objects or arrays, and -1 otherwise. The reason is that JMESPath
   * doesn't have any mechanisms for comparing objects or arrays, and doesn't
   * define how objects and arrays should be compared.
   * <p>
   * When the arguments are not of the same type -1 is returned.
   */
  @Override
  public int compare(T value1, T value2) {
    JmesPathType type1 = typeOf(value1);
    JmesPathType type2 = typeOf(value2);
    if (type1 == type2) {
      switch (type1) {
        case NULL:
          return 0;
        case BOOLEAN:
          return isTruthy(value1) == isTruthy(value2) ? 0 : -1;
        case NUMBER:
          return compareNumbers(toNumber(value1), toNumber(value2));
        case STRING:
          return compareStrings(toString(value1), toString(value2));
        case ARRAY:
          return deepEqualsArray(value1, value2) ? 0 : -1;
        case OBJECT:
          return deepEqualsObject(value1, value2) ? 0 : -1;
        default:
          throw new IllegalStateException(String.format("Unknown node type encountered: %s", value1.getClass().getName()));
      }
    } else {
      return -1;
    }
  }

  /**
   * Compares two strings by code point. {@link String#compareTo} compares
   * UTF-16 units, which orders characters outside the Basic Multilingual Plane
   * (encoded as surrogates, 0xD800-0xDFFF) before characters 0xE000-0xFFFF.
   */
  private static int compareStrings(String s1, String s2) {
    int length = Math.min(s1.length(), s2.length());
    for (int i = 0; i < length; i++) {
      char c1 = s1.charAt(i);
      char c2 = s2.charAt(i);
      if (c1 != c2) {
        if (c1 >= Character.MIN_SURROGATE && c2 >= Character.MIN_SURROGATE) {
          return codePointOrder(c1) - codePointOrder(c2);
        } else {
          return c1 - c2;
        }
      }
    }
    return s1.length() - s2.length();
  }

  /** Moves surrogates above 0xE000-0xFFFF, keeping the order within each range. */
  private static int codePointOrder(char c) {
    return Character.isSurrogate(c) ? c + 0x2000 : c - 0x800;
  }

  /**
   * Compares two numbers without losing precision: integers are compared as
   * longs, floating point numbers as doubles, and mixed or arbitrary precision
   * numbers as {@link BigDecimal}s.
   */
  private static int compareNumbers(Number n1, Number n2) {
    if (NumberHelper.isIntegral(n1) && NumberHelper.isIntegral(n2)) {
      return Long.compare(n1.longValue(), n2.longValue());
    }
    if (isFloatingPoint(n1) && isFloatingPoint(n2)) {
      return Double.compare(n1.doubleValue(), n2.doubleValue());
    }
    BigDecimal b1 = toBigDecimal(n1);
    BigDecimal b2 = toBigDecimal(n2);
    if (b1 == null || b2 == null) {
      return Double.compare(n1.doubleValue(), n2.doubleValue());
    }
    return b1.compareTo(b2);
  }

  private static boolean isFloatingPoint(Number n) {
    return n instanceof Double || n instanceof Float;
  }

  /**
   * Returns the exact value of the number, or null when it has none (NaN,
   * infinities and unknown {@link Number} implementations).
   */
  private static BigDecimal toBigDecimal(Number n) {
    if (n instanceof BigDecimal) {
      return (BigDecimal) n;
    } else if (n instanceof BigInteger) {
      return new BigDecimal((BigInteger) n);
    } else if (NumberHelper.isIntegral(n)) {
      return BigDecimal.valueOf(n.longValue());
    } else if (isFloatingPoint(n)) {
      double d = n.doubleValue();
      return (Double.isNaN(d) || Double.isInfinite(d)) ? null : new BigDecimal(d);
    } else {
      return null;
    }
  }

  private boolean deepEqualsArray(T value1, T value2) {
    List<T> values1 = toList(value1);
    List<T> values2 = toList(value2);
    int size = values1.size();
    if (size != values2.size()) {
      return false;
    }
    for (int i = 0; i < size; i++) {
      if (compare(values1.get(i), values2.get(i)) != 0) {
        return false;
      }
    }
    return true;
  }

  private boolean deepEqualsObject(T value1, T value2) {
    Collection<T> keys1 = getPropertyNames(value1);
    Collection<T> keys2 = getPropertyNames(value2);
    if (keys1.size() != keys2.size()) {
      return false;
    }
    Set<T> keySet2 = (keys2 instanceof Set) ? (Set<T>) keys2 : new HashSet<>(keys2);
    if (!keySet2.containsAll(keys1)) {
      return false;
    }
    for (T key : keys1) {
      if (compare(getProperty(value1, key), getProperty(value2, key)) != 0) {
        return false;
      }
    }
    return true;
  }

  /**
   * Throws {@link ArgumentTypeException} unless {@link RuntimeConfiguration#silentTypeErrors}
   * is true, in which case it returns a null value (<em>not</em> Java <code>null</code>).
   */
  @Override
  public T handleArgumentTypeError(Function function, String expectedType, String actualType) {
    if (silentTypeErrors) {
      return createNull();
    } else {
      throw new ArgumentTypeException(function, expectedType, actualType);
    }
  }

  @Override
  public FunctionRegistry functionRegistry() {
    return functionRegistry;
  }

  @Override
  public NodeFactory<T> nodeFactory() {
    return nodeFactory;
  }

  /**
   * Required method from the {@link java.util.Comparator} interface, returns
   * true when the argument is of the same class, or a subclass of, the receiver.
   */
  @Override
  public boolean equals(Object o) {
    return getClass().isInstance(o);
  }

  @Override
  public int hashCode() {
    return 31;
  }

  @Override
  @Deprecated
  public T getProperty(T value, String name) {
    return getProperty(value, createString(name));
  }
}
