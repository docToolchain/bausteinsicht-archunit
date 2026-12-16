# bausteinsicht-archunit

**Variant C** of the Bausteinsicht ArchUnit RFE
([docToolchain/Bausteinsicht#562](https://github.com/docToolchain/Bausteinsicht/issues/562)):
a Java adapter that lets one Bausteinsicht architecture model govern real Java code — in **both directions** — with **no intermediate diagram**.

The adapter is an ordinary Maven artifact; a project consumes it as a test dependency, points it at its `architecture.jsonc`, and the only thing a developer maintains is the **`codeMapping`** of elements to packages.

## The two contracts

| Direction | Contract | Entry point |
|-----------|----------|-------------|
| **Forward** | the Bausteinsicht **JSONC model** (elements carry `codeMapping`) | `BausteinsichtRules.check(Path model, JavaClasses)` builds ArchUnit rules and checks the code |
| **Reverse** | a language-neutral **`codegraph` JSON** | `CodeGraphExporter.export(classes, base)` dumps the real package graph for `bausteinsicht import-graph` to ingest as `asIs` |

The reverse exporter emits the *raw* package graph and does not read the model; Bausteinsicht owns `codeMapping` and projects that graph onto model elements.

## Layout

```
bausteinsicht-archunit/
├── adapter/       – the library, published as a Maven artifact
│   ├── ModelLoader           – JSONC (comments + trailing commas) → model, flattened to dotted ids
│   ├── BausteinsichtRules     – forward: model → ArchUnit rules
│   └── CodeGraphExporter      – reverse: JavaClasses → codegraph JSON
└── example-app/   – a STANDALONE sample project that consumes the adapter the way a real project would
    ├── architecture.jsonc    – the one model that drives both the check and `bausteinsicht`
    └── src/.../ArchitectureTest.java – one test: export the codegraph, then check the code
```

`adapter` and `example-app` are **separate** Maven projects: the app depends on the published adapter, it is not a module of it.

## Build & run

Publish the adapter to your local `~/.m2`, then build the sample app against it:

```bash
./mvnw install                 # in the repo root: installs org.doctoolchain.bausteinsicht:bausteinsicht-archunit-adapter
cd example-app
./mvnw verify                  # runs the architecture test and writes target/codegraph.json
```

Requires **JDK 8+** (both projects target `maven.compiler.release=8`; ArchUnit itself runs on Java 8). A Maven wrapper (`./mvnw`, pinned to 3.9.11) is included in both the root and `example-app`, so no Maven install is needed.

## Governing a project (what a consumer does)

1. Add the adapter as a test dependency:
   ```xml
   <dependency>
     <groupId>org.doctoolchain.bausteinsicht</groupId>
     <artifactId>bausteinsicht-archunit-adapter</artifactId>
     <version>0.1.0-SNAPSHOT</version>
     <scope>test</scope>
   </dependency>
   ```
2. Put a `codeMapping` on each element of `architecture.jsonc` (see `example-app/architecture.jsonc`):
   ```jsonc
   "api": { "kind": "container", "title": "API",
            "codeMapping": { "packages": ["com.acme.backend.api"] } }
   ```
3. Add one test that exports the code graph and checks the code (see `example-app/src/test/java/com/acme/ArchitectureTest.java`):
   ```java
   JavaClasses classes = new ClassFileImporter()
           .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS) // keep test classes out
           .importPackages("com.acme");
   CodeGraphExporter.writeJson(CodeGraphExporter.export(classes, "com.acme"),
           Paths.get("target", "codegraph.json")); // reverse: always, before the check
   BausteinsichtRules.check(Paths.get("architecture.jsonc"), classes); // forward
   ```

The code graph is written first and unconditionally, so a drift still leaves a `target/codegraph.json` to inspect even when the forward check fails.

## Round-trip with Bausteinsicht

From the app directory, after `./mvnw verify`:

```bash
bausteinsicht validate
bausteinsicht sync                              # renders the model to architecture.drawio
bausteinsicht import-graph target/codegraph.json # projects the real graph onto the model as asIs
bausteinsicht diff                              # compares asIs against the toBe target
```

Introduce a layer-skipping dependency (e.g. the API package reaching into the data package) and `./mvnw verify` fails with the violated rule, while `import-graph` + `diff` report the extra edge.

## License

TBD — to be aligned with the docToolchain organisation's policy before first release.
