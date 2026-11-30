/*
 * Copyright (c) 2016, Burt Intelligence AB and contributors
 * Copyright (c) 2026, GatlingCorp (https://gatling.io)
 * All rights reserved.
 *
 * Use of this source code is governed by the BSD 3-Clause license
 * found in the LICENSE.txt file at the root of this repository.
 */
package io.gatling.jmespath.function;

import io.gatling.jmespath.Adapter;
import io.gatling.jmespath.JmesPathType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A DSL for describing argument constraints of functions.
 *
 * <p>For example, this is how <code>join</code> describes its arguments:
 *
 * <p>
 *
 * <pre>
 * public JoinFunction() {
 *   super(
 *     ArgumentConstraints.typeOf(JmesPathType.STRING),
 *     ArgumentConstraints.arrayOf(ArgumentConstraints.typeOf(JmesPathType.STRING))
 *   );
 * }
 * </pre>
 *
 * I.e. accept exactly two argument, where the first must be a string and the second must be an
 * array of strings.
 *
 * <p>The static methods of this class can be used to compose constraints for most situations, but
 * you can also create your own constraints (that can be combined with other constraints) by
 * implementing the {@link ArgumentConstraint} interface.
 */
public final class ArgumentConstraints {
  private static final String EXPRESSION_TYPE = "expression";

  /**
   * Describes a heterogeneous list of arguments. Each argument is checked against the corresponding
   * constraint. An {@link ArityException} will be thrown when the number of arguments does not
   * exactly match the number of constraints.
   *
   * <p>May only be used as a top level constraint – and is already built in to {@link Function}, so
   * direct usage of this method should not be needed.
   */
  public static ArgumentConstraint listOf(ArgumentConstraint... constraints) {
    return new HeterogeneousListOf(constraints);
  }

  /**
   * Describes a homogeneous list of arguments, of fixed or variable length. An {@link
   * ArityException} will be thrown when there are fewer arguments than the specified minimum arity,
   * or when there are more arguments than the specified maximum arity.
   *
   * <p>May only be used as a top level constraint.
   */
  public static ArgumentConstraint listOf(int min, int max, ArgumentConstraint constraint) {
    return new HomogeneousListOf(min, max, constraint);
  }

  /**
   * Describes a homogeneous list of arguments without upper limit. An {@link ArityException} will
   * be thrown when there are fewer arguments than the specified minimum arity.
   *
   * <p>May only be used as a top level constraint.
   */
  public static ArgumentConstraint listOf(int min, ArgumentConstraint constraint) {
    return new VariadicListOf(min, constraint);
  }

  /**
   * Describes a single argument of any value. An {@link ArgumentTypeException} will be thrown when
   * the argument is an expression.
   */
  public static ArgumentConstraint anyValue() {
    return new AnyValue();
  }

  /**
   * Describes a single argument of a specified value type. An {@link ArgumentTypeException} will be
   * thrown when the argument is of the wrong type (as determined by {@link Adapter#typeOf}) or is
   * an expression.
   */
  public static ArgumentConstraint typeOf(JmesPathType type) {
    return new TypeOf(type);
  }

  /**
   * Describes a single argument that is of one of the specified value types. An {@link
   * ArgumentTypeException} will be thrown when the argument is not of one of the specified types
   * (as determined by {@link Adapter#typeOf}) or is an expression.
   */
  public static ArgumentConstraint typeOf(JmesPathType... types) {
    return new TypeOfEither(types);
  }

  /**
   * Describes a single argument that is an array. Each element in the array will be checked against
   * the specified constraint. An {@link ArgumentTypeException} is thrown when the argument does not
   * represent an array value.
   */
  public static ArgumentConstraint arrayOf(ArgumentConstraint constraint) {
    return new ArrayOf(constraint);
  }

  /**
   * Describes a single expression argument. An {@link ArgumentTypeException} will be thrown when
   * the argument is not an expression.
   */
  public static ArgumentConstraint expression() {
    return new Expression();
  }

  private ArgumentConstraints() {}

  private abstract static class BaseArgumentConstraint implements ArgumentConstraint {
    private final int minArity;
    private final int maxArity;
    private final String expectedTypeDescription;

    public BaseArgumentConstraint(int minArity, int maxArity, String expectedTypeDescription) {
      this.minArity = minArity;
      this.maxArity = maxArity;
      this.expectedTypeDescription = expectedTypeDescription;
    }

    protected <T> Iterator<ArgumentError> checkNoRemainingArguments(
        Iterator<FunctionArgument<T>> arguments, boolean expectNoRemainingArguments) {
      if (expectNoRemainingArguments && arguments.hasNext()) {
        return singletonIterator(ArgumentError.createArityError());
      } else {
        return emptyIterator();
      }
    }

    @Override
    public int minArity() {
      return minArity;
    }

    @Override
    public int maxArity() {
      return maxArity;
    }

    @Override
    public boolean arityViolated(int n) {
      return n < minArity || (maxArity >= 0 && maxArity < n);
    }

    @Override
    public String expectedType() {
      return expectedTypeDescription;
    }

    protected <U> Iterator<U> singletonIterator(U obj) {
      return Collections.singleton(obj).iterator();
    }

    protected <U> Iterator<U> emptyIterator() {
      return Collections.emptyIterator();
    }
  }

  private static class HomogeneousListOf extends BaseArgumentConstraint {
    private final ArgumentConstraint subConstraint;

    public HomogeneousListOf(int minArity, int maxArity, ArgumentConstraint subConstraint) {
      super(minArity, maxArity, subConstraint.expectedType());
      this.subConstraint = subConstraint;
    }

    @Override
    public <T> Iterator<ArgumentError> check(
        Adapter<T> runtime,
        Iterator<FunctionArgument<T>> arguments,
        boolean expectNoRemainingArguments) {
      int i = 0;
      for (; i < minArity(); i++) {
        if (!arguments.hasNext()) {
          return singletonIterator(ArgumentError.createArityError());
        } else {
          Iterator<ArgumentError> error = subConstraint.check(runtime, arguments, false);
          if (error.hasNext()) {
            return error;
          }
        }
      }
      for (; i < maxArity(); i++) {
        if (arguments.hasNext()) {
          Iterator<ArgumentError> error = subConstraint.check(runtime, arguments, false);
          if (error.hasNext()) {
            return error;
          }
        } else {
          break;
        }
      }
      return checkNoRemainingArguments(arguments, expectNoRemainingArguments);
    }
  }

  private static class HeterogeneousListOf extends BaseArgumentConstraint {
    private final ArgumentConstraint[] subConstraints;

    public HeterogeneousListOf(ArgumentConstraint[] subConstraints) {
      super(calculateMinArity(subConstraints), calculateMaxArity(subConstraints), null);
      this.subConstraints = subConstraints;
    }

    private static int calculateMinArity(ArgumentConstraint[] subConstraints) {
      int min = 0;
      for (ArgumentConstraint constraint : subConstraints) {
        min += constraint.minArity();
      }
      return min;
    }

    /**
     * Sums the maximum arities of the constraints, returning -1 (unbounded) when one of them is
     * unbounded and saturating at {@link Integer#MAX_VALUE}.
     */
    private static int calculateMaxArity(ArgumentConstraint[] subConstraints) {
      long max = 0;
      for (ArgumentConstraint constraint : subConstraints) {
        if (constraint.maxArity() < 0) {
          return -1;
        }
        max += constraint.maxArity();
      }
      return (int) Math.min(max, Integer.MAX_VALUE);
    }

    @Override
    public <T> Iterator<ArgumentError> check(
        Adapter<T> runtime,
        Iterator<FunctionArgument<T>> arguments,
        boolean expectNoRemainingArguments) {
      for (int i = 0; i < subConstraints.length; i++) {
        if (arguments.hasNext()) {
          Iterator<ArgumentError> error = subConstraints[i].check(runtime, arguments, false);
          if (error.hasNext()) {
            return error;
          }
        } else if (subConstraints[i].minArity() > 0) {
          return singletonIterator(ArgumentError.createArityError());
        }
      }
      return checkNoRemainingArguments(arguments, expectNoRemainingArguments);
    }
  }

  private static class VariadicListOf extends BaseArgumentConstraint {
    private final ArgumentConstraint subConstraint;

    public VariadicListOf(int minArity, ArgumentConstraint subConstraint) {
      super(minArity, -1, subConstraint.expectedType());
      this.subConstraint = subConstraint;
    }

    @Override
    public <T> Iterator<ArgumentError> check(
        Adapter<T> runtime,
        Iterator<FunctionArgument<T>> arguments,
        boolean expectNoRemainingArguments) {
      int i = 0;
      for (; arguments.hasNext(); ++i) {
        Iterator<ArgumentError> error = subConstraint.check(runtime, arguments, false);
        if (error.hasNext()) {
          return error;
        }
      }
      if (i < minArity()) {
        return singletonIterator(ArgumentError.createArityError());
      } else {
        return emptyIterator();
      }
    }
  }

  private abstract static class TypeCheck extends BaseArgumentConstraint {
    public TypeCheck(String expectedType) {
      super(1, 1, expectedType);
    }

    @Override
    public <T> Iterator<ArgumentError> check(
        Adapter<T> runtime,
        Iterator<FunctionArgument<T>> arguments,
        boolean expectNoRemainingArguments) {
      if (arguments.hasNext()) {
        Iterator<ArgumentError> error = checkType(runtime, arguments.next());
        if (error.hasNext()) {
          return error;
        } else {
          return checkNoRemainingArguments(arguments, expectNoRemainingArguments);
        }
      } else {
        return singletonIterator(ArgumentError.createArityError());
      }
    }

    protected abstract <T> Iterator<ArgumentError> checkType(
        Adapter<T> runtime, FunctionArgument<T> argument);
  }

  /**
   * A type check whose outcome depends only on the {@link JmesPathType} of a value, which lets
   * {@link ArrayOf} check array elements without wrapping each of them in a {@link
   * FunctionArgument}.
   */
  private abstract static class ValueTypeCheck extends TypeCheck {
    public ValueTypeCheck(String expectedType) {
      super(expectedType);
    }

    protected abstract boolean acceptsType(JmesPathType type);

    @Override
    protected <T> Iterator<ArgumentError> checkType(
        Adapter<T> runtime, FunctionArgument<T> argument) {
      if (argument.isExpression()) {
        return singletonIterator(
            (ArgumentError) ArgumentError.createArgumentTypeError(expectedType(), EXPRESSION_TYPE));
      } else {
        JmesPathType actualType = runtime.typeOf(argument.value());
        if (acceptsType(actualType)) {
          return emptyIterator();
        } else {
          return singletonIterator(
              (ArgumentError)
                  ArgumentError.createArgumentTypeError(expectedType(), actualType.toString()));
        }
      }
    }
  }

  private static class AnyValue extends ValueTypeCheck {
    public AnyValue() {
      super("any value");
    }

    @Override
    protected boolean acceptsType(JmesPathType type) {
      return true;
    }
  }

  private static class TypeOf extends ValueTypeCheck {
    private final JmesPathType expectedType;

    public TypeOf(JmesPathType expectedType) {
      super(expectedType.toString());
      this.expectedType = expectedType;
    }

    @Override
    protected boolean acceptsType(JmesPathType type) {
      return type == expectedType;
    }
  }

  private static class TypeOfEither extends ValueTypeCheck {
    private final JmesPathType[] expectedTypes;

    public TypeOfEither(JmesPathType[] expectedTypes) {
      super(createExpectedTypeString(expectedTypes));
      this.expectedTypes = expectedTypes;
    }

    private static String createExpectedTypeString(JmesPathType[] expectedTypes) {
      StringBuilder buffer = new StringBuilder();
      for (int i = 0; i < expectedTypes.length; i++) {
        buffer.append(expectedTypes[i]);
        if (i < expectedTypes.length - 2) {
          buffer.append(", ");
        } else if (i < expectedTypes.length - 1) {
          buffer.append(" or ");
        }
      }
      return buffer.toString();
    }

    @Override
    protected boolean acceptsType(JmesPathType type) {
      for (JmesPathType expectedType : expectedTypes) {
        if (expectedType == type) {
          return true;
        }
      }
      return false;
    }
  }

  private static class Expression extends TypeCheck {
    public Expression() {
      super(EXPRESSION_TYPE);
    }

    @Override
    protected <T> Iterator<ArgumentError> checkType(
        Adapter<T> runtime, FunctionArgument<T> argument) {
      if (!argument.isExpression()) {
        return singletonIterator(
            (ArgumentError)
                ArgumentError.createArgumentTypeError(
                    EXPRESSION_TYPE, runtime.typeOf(argument.value()).toString()));
      } else {
        return emptyIterator();
      }
    }
  }

  private static class ArrayOf extends BaseArgumentConstraint {
    private ArgumentConstraint subConstraint;

    public ArrayOf(ArgumentConstraint subConstraint) {
      super(1, 1, String.format("array of %s", subConstraint.expectedType()));
      this.subConstraint = subConstraint;
    }

    @Override
    public <T> Iterator<ArgumentError> check(
        Adapter<T> runtime,
        Iterator<FunctionArgument<T>> arguments,
        boolean expectNoRemainingArguments) {
      if (arguments.hasNext()) {
        FunctionArgument<T> argument = arguments.next();
        if (argument.isExpression()) {
          return singletonIterator(
              (ArgumentError)
                  ArgumentError.createArgumentTypeError(expectedType(), EXPRESSION_TYPE));
        } else {
          T value = argument.value();
          JmesPathType type = runtime.typeOf(value);
          if (type == JmesPathType.ARRAY) {
            Iterator<ArgumentError> error = checkElements(runtime, value);
            if (error.hasNext()) {
              return error;
            }
          } else {
            return singletonIterator(
                (ArgumentError)
                    ArgumentError.createArgumentTypeError(expectedType(), type.toString()));
          }
        }
        return checkNoRemainingArguments(arguments, expectNoRemainingArguments);
      } else {
        return singletonIterator(ArgumentError.createArityError());
      }
    }

    private <T> Iterator<ArgumentError> checkElements(Adapter<T> runtime, T value) {
      List<T> elements = runtime.toList(value);
      if (elements.isEmpty() || subConstraint instanceof AnyValue) {
        // array elements are always values, never expressions, and an array
        // of any value may mix types
        return emptyIterator();
      }
      JmesPathType elementType = null;
      for (T element : elements) {
        JmesPathType type = runtime.typeOf(element);
        if (elementType == null) {
          elementType = type;
        } else if (type != elementType) {
          return singletonIterator(createMixedTypesError(runtime, elements));
        }
      }
      if (subConstraint instanceof ValueTypeCheck) {
        if (((ValueTypeCheck) subConstraint).acceptsType(elementType)) {
          return emptyIterator();
        } else {
          return singletonIterator(createElementTypeError(elementType.toString()));
        }
      }
      List<FunctionArgument<T>> wrappedElements = new ArrayList<>(elements.size());
      for (T element : elements) {
        wrappedElements.add(FunctionArgument.of(element));
      }
      Iterator<FunctionArgument<T>> wrappedElementsIterator = wrappedElements.iterator();
      while (wrappedElementsIterator.hasNext()) {
        Iterator<ArgumentError> error =
            subConstraint.check(runtime, wrappedElementsIterator, false);
        if (error.hasNext()) {
          ArgumentError e = error.next();
          if (e instanceof ArgumentError.ArgumentTypeError) {
            return singletonIterator(
                createElementTypeError(((ArgumentError.ArgumentTypeError) e).actualType()));
          } else {
            return singletonIterator(e);
          }
        }
      }
      return emptyIterator();
    }

    private ArgumentError createElementTypeError(String actualType) {
      return ArgumentError.createArgumentTypeError(
          expectedType(), String.format("array containing %s", actualType));
    }

    private <T> ArgumentError createMixedTypesError(Adapter<T> runtime, List<T> elements) {
      Set<JmesPathType> types = new LinkedHashSet<>();
      for (T element : elements) {
        types.add(runtime.typeOf(element));
      }
      return createMixedTypesError(types);
    }

    private ArgumentError createMixedTypesError(Set<JmesPathType> types) {
      StringBuilder actualTypes = new StringBuilder("array containing ");
      Object[] typesArray = types.toArray();
      for (int i = 0; i < typesArray.length; i++) {
        actualTypes.append(typesArray[i].toString());
        if (i < typesArray.length - 2) {
          actualTypes.append(", ");
        } else if (i < typesArray.length - 1) {
          actualTypes.append(" and ");
        }
      }
      return ArgumentError.createArgumentTypeError(expectedType(), actualTypes.toString());
    }
  }
}
