---
name: assertj-extensions
description: 'Design and implement custom AssertJ assertion classes and conditions for WALA domain types. Use when extending AssertJ with new test fixtures, deciding between assertion methods and conditions, or implementing custom test support for WALA types. Covers the .is() vs .has() distinction and when to create conditions vs assertion classes. Not for general AssertJ usage guidance.'
metadata:
  namespace: system
---

# AssertJ Testing Patterns for WALA

This skill guides the design of custom AssertJ assertions for WALA domain types,
covering the decision between assertion classes and conditions, naming
conventions, and the `.is()` vs `.has()` distinction.

An assertion class and conditions are not mutually exclusive. Use conditions for
reusable, atomic predicates, and assertion methods for navigation,
domain-specific diagnostics, or bulk checks that delegate to AssertJ.

## The Core Decision: Assertion Classes and Conditions

### When to create an assertion class

Create a custom assertion class (extending `AbstractAssert` or
`AbstractObjectAssert`) when the type needs:

1. **A rich fluent API with multiple operations** — the type has several
   distinct assertions that benefit from chaining
1. **Navigation methods** that extract sub-objects and return new assertion
   types:
   - `ClassHierarchyAssert.lookupClass()` → returns `ObjectAssert<IClass>`
   - `IRAssert.instruction()` → returns `ObjectAssert<SSAInstruction>`
   - `TableAssert.row()` → returns `MapAssert`
1. **Complex validation** with custom error formatting (e.g., catching
   exceptions and formatting messages)
1. **Delegation to other assertions** for bulk operations:
   - `containsExactly()` delegates to collection assertions
   - `containsAll()` delegates to collection assertions

### When to create conditions

Create conditions (`Condition<T>`) when you need:

1. **Relational predicates** — a relationship between objects:
   - `PointerAnalysisConditions.mayAlias(pk1, pk2)` — the analysis *has* an
     aliasing pair
   - `IClassHierarchyConditions.subclassOf(sub, super)` — the hierarchy *has* a
     subclass relationship
   - `EdgeManagerConditions.edge(source, target)` — the graph *has* an edge
   - `DominatorsConditions.immediateDominator(node, idom)` — the dominators
     *have* an immediate dominator relationship
   - `IntSetConditions.overlaps(other)` — the set *is* overlapping with another
   - `IntSetConditions.disjointFrom(other)` — the set *is* disjoint from another

1. **Simple boolean properties** that are composable with `.has()` or `.is()`:
   - `AtomConditions.classDescriptor`
   - `LogsConditions.powerOfTwo`
   - `BitVectorBaseConditions.bitSet(int)`
   - `IntSetConditions.size(int)`, `IntSetConditions.contains(int)`

1. **Predicates that don't need complex error formatting** beyond what
   `Condition` provides

## Naming Conventions

### Condition names should read well with `.is()`

When naming conditions that will be used with `.is()`, choose names that read
naturally:

- ✅ `disjointFrom(x)` → `.is(disjointFrom(x))`
- ❌ `isDisjointFrom(x)` → `.is(isDisjointFrom(x))` (redundant "is")
- ✅ `overlaps(x)` → `.is(overlaps(x))`
- ✅ `sameValueAs(x)` → `.is(sameValueAs(x))`
- ✅ `subsetOf(x)` → `.is(subsetOf(x))`

### Condition names for `.has()`

For conditions used with `.has()`, use noun or verb phrases that describe a
property:

- ✅ `size(int)` → `.has(size(2))`
- ✅ `contains(int)` → `.has(contains(42))`
- ✅ `edge(source, target)` → `.has(edge("a", "b"))`

## The `.is()` vs `.has()` Distinction

This is the key semantic distinction:

### Use `.has()` for properties and relations the object possesses

`.has()` checks whether the object **has** some property or relationship:

```java
assertThat(set).has(size(2));
assertThat(set).has(contains(42));
assertThat(graph).has(edge("a", "b"));
assertThat(cha).has(subclassOf(stringClass, objectClass));
assertThat(pa).has(mayAlias(pk1, pk2));
assertThat(d).has(immediateDominator(i, 0));
assertThat(bv).has(max(55));
assertThat(bv).has(bitSet(55));
```

These describe what the object **is** or **has** — including relations it
possesses between other objects (edges, subclass relationships, aliasing pairs,
dominator relationships).

### Use `.is()` for direct comparisons between same-domain objects

`.is()` checks a **direct relationship between the object and another object of
the same domain**:

```java
assertThat(set).is(overlaps(otherSet));
assertThat(set).is(disjointFrom(otherSet));
assertThat(set).is(sameValueAs(otherSet));
assertThat(set).is(subsetOf(otherSet));
```

These describe how the object **relates to** another object of the same type.

### Summary table

| Mechanism | Use for | Examples |
| --- | --- | --- |
| `.has()` | Possessed properties & relations | `size`, `edge`, `mayAlias` |
| `.is()` | Direct same-domain comparisons | `overlaps`, `disjointFrom` |

## Assertion Class Structure

### Inheritance pattern

For types with multiple implementations, use an abstract base class:

```java
public abstract class AbstractIntSetAssert<
        SELF extends AbstractIntSetAssert<SELF, ACTUAL>, ACTUAL extends IntSet>
    extends AbstractObjectAssert<SELF, ACTUAL> {
  
  // Common assertions here
  
  // For IntSet, contents are unordered; use containsExactlyInOrder for iteration-order checks.
  public SELF containsExactly(int... expectedElements) {
    isNotNull();
    toCollection()
        .containsExactlyInAnyOrderElementsOf(Arrays.stream(expectedElements).boxed().toList());
    return myself;
  }
}

public class IntSetAssert extends AbstractIntSetAssert<IntSetAssert, IntSet> {
  // IntSet-specific assertions
}

public class SparseIntSetAssert extends AbstractIntSetAssert<SparseIntSetAssert, SparseIntSet> {
  // Keep containsExactly unordered; override containsExactlyInOrder for an efficient ordered check.
}
```

### Navigation methods

Navigation methods extract sub-objects and return new assertion types:

```java
import com.ibm.wala.util.collections.HashSetFactory;

public AbstractCollectionAssert<?, Collection<? extends Integer>, Integer, ObjectAssert<Integer>>
    toCollection() {
  isNotNull();
  final Set<Integer> collection = HashSetFactory.make();
  actual.foreach(collection::add);
  return Assertions.assertThat(collection);
}

public ObjectAssert<IClass> lookupClass(TypeReference typeReference) {
  isNotNull();
  return Assertions.assertThat(actual.lookupClass(typeReference))
      .as("class for <%s>", typeReference);
}
```

### Complex bulk operations

Operations that delegate to other assertions should stay as methods:

```java
public SELF containsExactly(int... expectedElements) {
  isNotNull();
  toCollection()
      .containsExactlyInAnyOrderElementsOf(Arrays.stream(expectedElements).boxed().toList());
  return myself;
}

public SELF containsExactlyInOrder(int... expectedElements) { ... }

public SELF containsAll(int... expectedElements) {
  isNotNull();
  toCollection().containsAll(Arrays.stream(expectedElements).boxed().toList());
  return myself;
}
```

## Condition Class Structure

### Simple conditions

```java
public class IntSetConditions {
  public static Condition<IntSet> contains(int expectedElement) {
    return new Condition<>(
        actual -> actual.contains(expectedElement), "contains %d", expectedElement);
  }

  public static Condition<IntSet> size(final int expectedSize) {
    return new Condition<>(actual -> actual.size() == expectedSize, "size %d", expectedSize);
  }
}
```

### Relational conditions

```java
public static Condition<IntSet> overlaps(IntSet other) {
  return new Condition<>(actual -> actual.containsAny(other), "overlaps %s", other);
}

public static Condition<IntSet> disjointFrom(IntSet other) {
  return new Condition<>(actual -> !actual.containsAny(other), "disjoint from %s", other);
}
```

### Verbose conditions

For conditions that benefit from detailed error messages:

```java
public static <T extends BitVectorBase<T>> Condition<T> max(int expectedMax) {
  return VerboseCondition.verboseCondition(
      actual -> actual.max() == expectedMax,
      "max bit %s".formatted(expectedMax),
      actual -> " instead of %s".formatted(actual.max()));
}
```

## Decision Tree

- **Need test support for a type?**
  - **Does it need navigation, domain-specific diagnostics, or bulk checks?**
    - **Yes** → Add those as methods on a custom assertion class
      - Need navigation to sub-objects? → Return the appropriate assertion type
      - Need bulk operations? → Delegate to standard AssertJ assertions
  - **Does it have reusable, atomic predicates?**
    - **Yes** → Add conditions; use `.has()` for properties/possessed relations
      and `.is()` for direct same-domain comparisons
  - Apply both approaches when both kinds of test support are useful; otherwise
    use standard AssertJ assertions

## Examples from WALA

### Good: Assertion class with navigation

```java
public class ClassHierarchyAssert extends AbstractObjectAssert<ClassHierarchyAssert, IClassHierarchy> {
  public AbstractCollectionAssert<?, Collection<? extends IClass>, IClass, ObjectAssert<IClass>>
      immediateSubclassesOf(IClass klass) {
    isNotNull();
    return Assertions.assertThat(actual.getImmediateSubclasses(klass))
        .as("immediate subclasses of <%s>", klass);
  }

  public ObjectAssert<IClass> lookupClass(TypeReference typeReference) {
    isNotNull();
    return Assertions.assertThat(actual.lookupClass(typeReference))
        .as("class for <%s>", typeReference);
  }
}
```

### Good: Conditions for relational predicates

```java
public class IClassHierarchyConditions {
  public static Condition<IClassHierarchy> implementsInterface(IClass c, IClass i) {
    return new Condition<>(
        actual -> actual.implementsInterface(c, i), "%s implements interface %s", c, i);
  }

  public static Condition<IClassHierarchy> subclassOf(IClass subClass, IClass superClass) {
    return new Condition<>(
        actual -> actual.isSubclassOf(subClass, superClass),
        "%s is subclass of %s", subClass, superClass);
  }
}
```

### Good: Mixed approach (IntSet family)

```java
// AbstractIntSetAssert has navigation and bulk operations
public class AbstractIntSetAssert<...> extends AbstractObjectAssert<...> {
  public AbstractCollectionAssert<?, ...> toCollection() { ... }
  public SELF containsExactly(int... expectedElements) { ... }
  public SELF doesNotContainAny(int... elements) { ... }
}

// IntSetConditions has simple properties and relational predicates
public class IntSetConditions {
  // Simple properties (use .has())
  public static Condition<IntSet> size(final int expectedSize) { ... }
  public static Condition<IntSet> contains(int expectedElement) { ... }
  
  // Relational predicates (use .is())
  public static Condition<IntSet> overlaps(IntSet other) { ... }
  public static Condition<IntSet> disjointFrom(IntSet other) { ... }
  public static Condition<IntSet> sameValueAs(IntSet other) { ... }
  public static Condition<IntSet> subsetOf(IntSet other) { ... }
}
```

## Common Mistakes to Avoid

1. **Don't put relations the object possesses as assertion methods** — they
   belong in conditions (e.g., `mayAlias`, `subclassOf`, `edge`)
1. **Don't use `.is()` for properties or relations the object possesses** — use
   `.has()` instead
1. **Don't use `.has()` for direct comparisons between same-domain objects** —
   use `.is()` instead
1. **Don't name conditions with redundant "is"** — `disjointFrom` not
   `isDisjointFrom`
1. **Don't create assertion classes for types that only need simple
   predicates** — use conditions alone (like `BitVectorBase`)
1. **Don't duplicate the same predicate logic in a method and a condition** —
   keep the reusable predicate as a condition, and distinct navigation,
   domain-diagnostic, or bulk operations as methods

## Testing Your Assertions

Always test both success and failure cases:

```java
@Test
void testsIntSetAssertions() {
  IntSet set = SparseIntSet.pair(42, 99);
  
  // Success cases
  assertThat(set).has(size(2));
  assertThat(set).has(contains(42));
  assertThat(set).is(overlaps(SparseIntSet.singleton(42)));
  
  // Failure cases
  assertThatThrownBy(() -> assertThat(set).has(size(3)))
      .isInstanceOf(AssertionError.class);
  assertThatThrownBy(() -> assertThat(set).is(overlaps(SparseIntSet.singleton(100))))
      .isInstanceOf(AssertionError.class);
}
```

## Migration Guide

When migrating from assertion methods to conditions:

1. Identify relational predicates (relationships with other objects)
1. Move them to a conditions class
1. Update tests to use `.is()` or `.has()` instead of the method
1. Keep navigation methods and bulk operations as assertion class methods
1. Remove the old methods from the assertion class

Example:

```java
// Before
assertThat(set).overlaps(otherSet);
assertThat(set).isDisjointFrom(otherSet);

// After
assertThat(set).is(overlaps(otherSet));
assertThat(set).is(disjointFrom(otherSet));
```
