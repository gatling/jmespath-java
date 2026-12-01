# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Java implementation of [JMESPath](http://jmespath.org/) (`io.gatling` groupId, `gatling-jmespath-*` artifacts, Java 11 target, Maven multi-module). `jmespath-core` holds the parser, runtime and built-in functions; `jmespath-jackson2` is the only adapter module (Jackson 2 `JsonNode`, Java package `io.gatling.jmespath.jackson`).

## Build and test

The JMESPath compliance suite is a git submodule at `jmespath-core/src/test/resources/jmespath.test`. The root POM runs `git submodule update --init --recursive` during `initialize`, and CI checks out submodules.

```sh
mvn clean verify                           # full build, as CI but CI skips spotless:apply (CI uses JDK 25; bytecode targets Java 11 with maven.compiler.release)
mvn test -pl jmespath-core                 # core only
mvn test -pl jmespath-jackson2 -am         # Jackson module (-am builds core, whose test-jar it depends on)
mvn test -pl jmespath-core -Dtest=ParserTest
mvn test -pl jmespath-core -Dtest='JcfTest#methodName'
mvn verify -PRelease -Dgpg.skip -Dgit.tag=v1.2.3   # dry run of a release build (sources, javadoc), without signing
```

Tests are JUnit 6 (Jupiter) + Hamcrest 3, compiled for Java 17 (`maven.compiler.testRelease`, required by JUnit 6) while the library targets Java 11. Spotless (`mvn spotless:apply`) runs `apply` automatically in `process-resources`, then `check` in the same phase (not in `verify`: after shading, the core module's POM is `target/dependency-reduced-pom.xml` and Spotless would find no sources under `target/`): any local build reformats sources with google-java-format and fixes license headers. CI passes `-Dspotless.apply.skip` so that `check` fails on pull requests with unformatted code instead of fixing it silently. The compiler runs with `-Xlint:deprecation -Xlint:unchecked`.

## Versioning, release and CI

- Versioning is driven by the `maven-git-versioning-extension` (`.mvn/`): the `0.0.0` in the POMs is a placeholder; on a branch the version becomes `<branch>-SNAPSHOT`, on a `vX.Y.Z` tag it becomes `X.Y.Z`. Never edit the versions in the POMs. `.git-versioned-pom.xml` files are generated and ignored.
- Releases are done by pushing a `v*` tag: `.github/workflows/release.yml` deploys to the Gatling staging repository on CodeArtifact with the `Release` profile (sources, javadoc, GPG signing).
- `.github/workflows/ci.yml` runs `mvn clean verify` on pull requests and `main`; Dependabot PRs (Maven and GitHub Actions, weekly) are rebase-merged by `auto-merge.yml` once the build passes. These files are ported from `gatling/gatling-maven-plugin`; keep them in sync with it, except that the build workflow sets up Java directly: dependencies all come from Maven Central, and only the release workflow needs CodeArtifact (AWS role and staging repository).
- This is a fork of `burtcorp/jmespath-java` (archived in 2024), published as `io.gatling:gatling-jmespath-*` with `io.gatling.jmespath` packages to avoid classpath conflicts with the original. It stays under the original BSD license: never use Gatling's Apache license header here.
- License headers (`src/etc/`, applied by Spotless): files still as in upstream carry only Burt's copyright (`header-original.txt`); files Gatling created or modified also carry GatlingCorp's (`header-modified.txt`), the default. Upstream files are listed in the root `pom.xml`, in both the `includes` of the first Spotless format and the `excludes` of the second: when you modify one of them, remove it from both lists so that it gets GatlingCorp's copyright. Reformatting and the `io.burt` to `io.gatling` package rename don't count as modifications.
- Gatling's `JmesPathSubsets` (gatling-core) reads the private fields `SequenceNode.nodes`, `PropertyNode.rawPropertyName`, `IndexNode.index` and `ProjectionNode.projection` by reflection: keep these names.

## Architecture

**Pipeline:** `Adapter.compile(String)` → `ExpressionParser.fromString` parses with an ANTLR 4 grammar (`jmespath-core/src/main/antlr4/io/gatling/jmespath/parser/JmesPath.g4`; parser/visitor classes are generated at build time, not checked in) → the `ExpressionParser` visitor builds a tree of `node/*Node` objects via the runtime's `NodeFactory` (default `StandardNodeFactory`) → the root `Node` is the `Expression<T>` whose `search(T)` evaluates it. Compiled expressions are immutable and thread-safe.

**Generic over the value type `T`:** nothing in core knows the concrete JSON representation. All type inspection, conversion and construction (`typeOf`, `toList`, `getProperty`, `createString`, `parseString`, `compare`, …) goes through `Adapter<T>`. Nodes and functions must only manipulate values through the adapter. `BaseRuntime<T>` implements the shared parts (comparison, `compile`, function registry, node factory); an adapter module is a single `*Runtime` class extending it. `jcf.JcfRuntime` in core works on plain `Map`/`List`/`String`/`Number`/`Boolean` and exists mainly to prove core has no runtime-specific behavior.

**Functions:** each built-in is a `function/*Function` class extending `BaseFunction`, registered in `FunctionRegistry.defaultRegistry()`. The JMESPath name defaults to the snake_cased class name minus `Function` (`SortByFunction` → `sort_by`). Argument checking is declared via the `ArgumentConstraints` DSL in the constructor, so `callFunction` can assume valid types. Abstract helpers (`MathFunction`, `ArrayMathFunction`, `CompareByFunction`, …) cover common shapes. `RuntimeConfiguration` carries the registry and `silentTypeErrors` (type errors yield `null` instead of throwing).

**Shading:** `jmespath-core` shades and relocates the ANTLR runtime to `io.gatling.jmespath.antlr` so the published artifact has no external dependencies.

## Tests shared across runtimes

`jmespath-core` publishes a test-jar consumed by the Jackson module. Two abstract suites define runtime correctness:

- `JmesPathRuntimeTest<T>` — large hand-written suite; subclasses implement `createRuntime(RuntimeConfiguration)` (e.g. `JacksonTest`).
- `JmesPathComplianceTest<T>` — runs every case from the official `jmespath.test/tests/*.json` as dynamic tests (`@TestFactory compliance()`, one container per feature file); subclasses implement `runtime()` (e.g. `JacksonComplianceTest`).

A new adapter needs one subclass of each. Changes to core behavior should be verified against both JCF and Jackson (`mvn test` from root), since runtimes differ in number, ordering and null handling.
