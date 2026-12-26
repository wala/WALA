# WALA Release Notes

## Version 1.10.0

### Functionality changes

#### Non-null inputs for successor queries and labeled graph construction

**Breaking for nullness-checked code.**
`DelegatingNumberedEdgeManager.getSuccNodeNumbers(T)` requires a non-null
node, and `SlowSparseNumberedLabeledGraph(U)` requires a non-null default
label. Check nullable inputs before calling these APIs. To create a graph
without a default label, use the no-argument constructor.

Passing null to either API throws `IllegalArgumentException` at runtime.
See [#2261](https://github.com/wala/WALA/pull/2261).

#### Graph traversals and singleton iterators require non-null inputs

**Breaking for nullness-checked code.** The root iterator passed to
`DFS.iterateFinishTime` or to a `BFSIterator`, `NumberedDFSDiscoverTimeIterator`,
`SCCIterator`, or `SlowDFSFinishTimeIterator` constructor must be non-null.
The `NonNullSingletonIterator` constructor requires a non-null element.
Check nullable inputs before calling these APIs. Passing a null root
iterator or singleton element throws `IllegalArgumentException` at runtime.
See [#2255](https://github.com/wala/WALA/issues/2255).

#### Sparse long set backing arrays can be null

**Breaking for nullness-checked subclasses.** `SparseLongSet.elements`
declares that an empty set can have a null backing array. Check the array
before accessing it in a subclass.

Copying an empty `SparseLongSet` works when its backing array is null.
Subset checks give the same result for either empty-set representation.
`SparseLongSet.add` skips unused slots in a mutable set's backing array.

#### Nullness contracts for bit-vector integer sets

**Breaking for nullness-checked code.** `BitVectorIntSet.isSubset(IntSet)`
requires a non-null operand, matching `IntSet.isSubset(IntSet)`. Check
nullable operands before calling it.

`BimodalMutableIntSet.intersection(IntSet)` declares a non-null result.
See [#2251](https://github.com/wala/WALA/pull/2251).

#### Integer set operations require non-null set arguments

**Breaking for nullness-checked code.** The `BitVectorIntSet(IntSet)` and
`MutableSparseIntSet(IntSet)` copy constructors require a non-null source.
Each method below also requires a non-null set argument.

* `BitVectorIntSet.addAll(IntSet)` and `sameValue(IntSet)`
* `MutableSparseIntSet.copySet(IntSet)`, `addAll(SparseIntSet)`, and `make(IntSet)`
* `SparseIntSet.isSubset(IntSet)`

Check nullable arguments before calling these APIs. Passing null still
throws `IllegalArgumentException`. See [#2255](https://github.com/wala/WALA/issues/2255).

#### Dataflow operators require a non-null destination

**Breaking for nullness-checked code.** The `evaluate` methods on
`BitVectorFilter`, `BitVectorIdentity`, `BitVectorKillAll`, `BitVectorKillGen`,
`BitVectorMinusVector`, `BitVectorOr`, `BitVectorUnionConstant`,
`BitVectorUnionVector`, `BooleanIdentity`, `UnaryBitVectorUnion`,
`TrueOperator`, and `UnaryOr` require a non-null left-hand side.
`BitVectorFilter.evaluate` also requires a non-null right-hand side, and
`BitVectorVariable.copyState` requires a non-null source. Check nullable
arguments before calling these methods. See [#2255](https://github.com/wala/WALA/issues/2255#dataflow).

#### Process launchers require a command

**Breaking for nullness-checked subclasses.** The string overload of
`Launcher.spawnProcess` requires a non-null command. Check nullable commands
before calling it. `BasicLauncher.launch()` rejects an unset command with
`IllegalArgumentException` before invoking `spawnProcess`.
See [#2255](https://github.com/wala/WALA/issues/2255#process-launcher).

#### Sparse integer set backing arrays can be null

**Breaking for nullness-checked subclasses.** `SparseIntSet.elements`
declares that an empty set can have a null backing array. Check the array
before accessing it in a subclass.

`MutableSparseIntSet.copySet` preserves the values when a set is copied
onto itself. `SparseIntSet.add` ignores unused backing array slots,
including when it adds a value to a mutable sparse set after `clear()`.

#### `RtJar` handles root paths and missing runtime JARs

`RtJar.getRtJar` skips `JarFile` entries whose paths are filesystem roots
and continues searching. Those entries previously caused a
`NullPointerException`.

The `RtJar` command exits successfully without output when
`sun.boot.class.path` is unset or the search finds no runtime JAR. These
cases previously threw `NullPointerException` and
`CastToNonNullFailedException`, respectively. The command also closes each
JAR it opens. See [#2240](https://github.com/wala/WALA/pull/2240).

#### `IntSetUtil.makeMutableCopy` requires a non-null input

**Breaking for nullness-checked code.** `IntSetUtil.makeMutableCopy(IntSet)`
requires a non-null set and returns a non-null mutable copy on success.
Check nullable inputs before calling it. A null argument throws
`IllegalArgumentException`, as before.

`IntSetUtil` makes its built-in factory available to calls made during
construction of a factory configured through `com.ibm.wala.mutableIntSetFactory`.

#### `HeapTracer` declares its root and result nullness

**Breaking for nullness-checked code.** The `HeapTracer` constructor and
`HeapTracer.traceHeap(Collection, boolean)` require a non-null collection of
non-null root instances. `traceHeap` declares its nullable result. Check the
result for `null` before using it. `HeapTracer.Result.toString()` declares a
non-null return value.

`HeapTracer` can initialize on supported JDKs that use `HashMap$Node` for
hash map entries. It previously failed while loading `HashMap$Entry`.

#### Primitive iterators throw on exhaustion

**Breaking:** `IntIterator.next()` and `LongIterator.next()` now specify
`NoSuchElementException` when the iteration has no more elements.
Third-party implementations must honor this exhaustion contract.

The iterators returned by `SparseIntSet`, `SparseLongSet`,
`BitVectorIntSet`, `SemiSparseMutableIntSet`, and
`SSASwitchInstruction.iterateLabels()` now follow this contract. Previously,
some implementations returned sentinel or unused storage values, threw
unrelated exceptions, or restarted iteration after exhaustion.

Callers that relied on values or other exceptions after exhaustion must
check `hasNext()` before calling `next()`, or handle
`NoSuchElementException`.

#### `Iterator2Iterable` requires a non-null iterator

**Breaking for nullness-checked code:** The constructor and `make(Iterator)`
factory of `com.ibm.wala.util.collections.Iterator2Iterable` no longer accept
a nullable iterator parameter. Callers must supply a non-null iterator; use
`Collections.emptyIterator()` when there are no elements to iterate over.

`Iterator2Iterable.iterator()` now declares a non-null return type, matching
the `Iterable.iterator()` contract. These changes tighten the nullness
annotations without adding runtime argument validation.
See [#2174](https://github.com/wala/WALA/pull/2174).

#### Discover-time DFS iterator return nullness

**Breaking for nullness-checked subclasses:**
`NumberedDFSDiscoverTimeIterator.getPendingChildren(T)` now declares a
nullable return. The protected method returns `null` for an undiscovered
node. Check the result for `null` before using the iterator.

`DFSDiscoverTimeIterator.next()` now has a non-null return type under
the package's `@NullMarked` default.
See [#2232](https://github.com/wala/WALA/pull/2232).

#### Graph neighbor queries require non-null nodes

**Breaking for nullness-checked code:**
`com.ibm.wala.util.graph.EdgeManager.getPredNodes(T)` and `getSuccNodes(T)`
now require non-null node arguments. This contract also applies through
`Graph` and `NumberedGraph`, and the corresponding signatures in
implementations such as `AbstractGraph` have been updated. Callers must
check nullable nodes before querying their neighbors.

The label-specific `getPredNodes(T, U)` and `getSuccNodes(T, U)` overloads in
`SparseNumberedLabeledEdgeManager` also require non-null nodes. Runtime
behavior is unchanged: `BasicEdgeManager` and the unlabeled neighbor-query
overloads in `SparseNumberedLabeledEdgeManager` retain nullable parameters
and return empty iterators for null nodes.

`com.ibm.wala.util.graph.NumberedEdgeManager.getPredNodeNumbers(T)` and
`getSuccNodeNumbers(T)` also require non-null nodes. This applies through
`NumberedGraph` and the updated overrides, including the label-specific
overloads in `SparseNumberedLabeledEdgeManager`. The unlabeled overloads on
that concrete class accept null and return empty sets.

#### `NodeManager.containsNode` requires a non-null node

**Breaking for nullness-checked code:**
`com.ibm.wala.util.graph.NodeManager.containsNode(T)` requires a non-null
node. The requirement also applies through `Graph`, `NumberedGraph`, and
updated overrides such as `AbstractGraph.containsNode`. Check a nullable
node before testing membership. Calls through the concrete types
`BasicNodeManager` and `SlowNumberedNodeManager` accept nullable nodes.

**Breaking:** `ExtensionGraph.getNumber(T)`, `getPredNodeNumbers(T)`, and
`getSuccNodeNumbers(T)` throw `IllegalArgumentException` for a null node,
including when the wrapped graph accepts a null membership query. Check
nullable nodes before calling these methods.

If the wrapped graph reports no edge to a null destination,
`ExtensionGraph.hasEdge` also reports no edge.

#### `NumberedNodeManager.getNumber` requires a non-null node

**Breaking for nullness-checked code.** `NumberedNodeManager.getNumber(T)`
requires a non-null node. The requirement also applies through `NumberedGraph`,
`AbstractNumberedGraph`, `DelegatingNumberedNodeManager`, and `ExtensionGraph`.
Check nullable nodes before looking up their numbers. Calls through
`SlowNumberedNodeManager` accept null and return `-1`.

`SparseNumberedEdgeManager.hasEdge(T, T)` returns `false` if either endpoint
is null, including when its node manager rejects null.

#### `EdgeManager.hasEdge` requires non-null endpoints

**Breaking for nullness-checked code:**
`com.ibm.wala.util.graph.EdgeManager.hasEdge(T, T)` requires non-null source
and destination nodes. The requirement also applies through `Graph`,
`NumberedGraph`, and updated overrides such as `AbstractGraph.hasEdge`.
Check nullable endpoints before calling `hasEdge`.

This is a change to the nullness annotations. Code that calls
`BasicEdgeManager.hasEdge` through the concrete type can pass nullable
endpoints.

#### `IVector` and `SparseVector` expose nullable lookup results

**Breaking for nullness-checked code:**
`com.ibm.wala.util.collections.IVector.get(int)` and
`SparseVector.get(int)` now explicitly return a nullable value, even when
the element type `T` is non-null. Callers must handle a possible `null`
result for an unset index before using the value as non-null.

Lookup and iteration behavior at runtime are unchanged. Iteration still
returns stored values of type `T`, including stored nulls when `T` permits
them.

#### `SimpleVector` and dependent lookup APIs expose nullable results

**Breaking for nullness-checked code:** `SimpleVector.get(int)` now explicitly
returns a nullable value for an unset position. The following dependent APIs
also declare their existing nullable results:

* `BasicTree.getChild(int)` returns null for an unset child.
* `OrderedMultiGraph.getSuccessor(T, int)`, including the
  `BasicOrderedMultiGraph` implementation, may return null for an unassigned
  successor position.
* `Table.getElement(int, int)` and `getColumnHeading(int)` may return null for
  missing cells and headings, respectively.
* `Table.row2Map(int)`, `Query.selectStarWhereEquals`, and
  `Query.selectStarWhere` return maps whose values may be null.
  `Query.selectWhereEquals` returns a collection whose elements may be null.

Callers must handle nullable lookup results and use nullable value or element
types for returned maps and collections. Predicates passed to
`Query.selectStarWhere` must accept null for missing cells. `Table.addRow` and
`removeRow` now accept maps with nullable values.

#### Equality queries skip rows with missing filter cells

`Query.selectStarWhereEquals`, `Query.selectWhereEquals`, and both
`Query.viewWhereEquals` overloads skip rows with a missing filter cell.
An unknown filter column yields no matches. Both cases previously could
throw `NullPointerException`.

**Breaking for nullness-checked code.** `Query.selectStarWhereEquals` requires
a non-null table, column name, and comparison value. To find missing cells
in a known column, use `Query.selectStarWhere(table, column, Objects::isNull)`.

#### Empty hash sets can use nullable element types

`HashSetFactory.make()` supports nullable element types.
`ParanoidHashSet` now accepts a null element.

#### `MultiMap.get(null)` never creates a mapping

**Breaking:** `com.ibm.wala.util.collections.MultiMap.get` now explicitly
accepts a nullable key and returns an empty set for `null`. In
`HashSetMultiMap` and `ArraySetMultiMap`, this lookup never creates a mapping,
including when the
map was constructed with `create = true`. Previously, those maps could create
a mapping for `null` and return its live value set. Callers that use lookup
to create a mapping must supply a non-null key.

`MultiMap` now explicitly requires non-null keys and values, including values
added through returned sets. The `put` methods inherited by `HashSetMultiMap`
and `ArraySetMultiMap` no longer annotate their value parameter as nullable.
Code checked by a nullness analyzer must supply non-null values.

#### `SparseNumberedLabeledEdgeManager.addEdge` requires a default or explicit label

**Breaking:**
`com.ibm.wala.util.graph.labeled.SparseNumberedLabeledEdgeManager.addEdge(src,
dst)`
now throws `IllegalArgumentException` with the message
`no default label configured` when no default label was configured,
regardless of whether JVM assertions are enabled. Previously, this case
threw `AssertionError` with assertions enabled; with assertions disabled,
it threw `IllegalArgumentException` with the message `null o`.

Callers must configure a non-null default label in the constructor or use
`addEdge(src, dst, label)` with an explicit non-null label. The explicit-label
overload no longer annotates its label parameter as nullable, so nullness
analyzers now reject null labels.

#### `LongSetUtil` declares non-null results

`LongSetUtil.make()`, `makeMutableCopy(LongSet)`, and
`getDefaultLongSetFactory()` return non-null values on success.
A factory configured through `com.ibm.wala.mutableLongSetFactory` can call
`LongSetUtil.make()` during construction and use the built-in factory.

#### `DataflowSolver.getIn` and `getOut` now reject missing variables

`com.ibm.wala.dataflow.graph.DataflowSolver.getIn(Object)` and
`getOut(Object)` now throw `NullPointerException` if the supplied node has no
initialized IN or OUT variable, respectively, including when the node is
`null`. These checks run regardless of whether JVM assertions are enabled.

Previously, `getIn` returned `null` for a missing variable. `getOut` threw
`AssertionError` when assertions were enabled and returned `null` when they
were disabled.

Callers must ensure that the solver's variables have been initialized and
that the requested node belongs to the problem's flow graph. `getOut` also
requires the problem to provide node transfer functions. Code that relied
on a `null` result or caught `AssertionError` must be updated accordingly.

#### `Dominators.getIdom(null)` returns `null` for both graph implementations

`com.ibm.wala.util.graph.dominators.Dominators.getIdom(null)` now returns
`null` for both generic and numbered graphs. With JVM assertions enabled,
the numbered implementation previously threw `AssertionError`.

**Breaking for nullness-checked subclasses.** The protected `getInfo(T)`
method requires a non-null node. Subclasses must check nullable nodes before
calling it.

#### `Logs.binaryLogUp` overloads deprecated

The `com.ibm.wala.util.math.Logs.binaryLogUp(int)` and `binaryLogUp(long)`
methods are now deprecated with `@Deprecated(since = "1.10.0")`. They are not
used outside WALA's own unit tests and may be removed in a future release.

**Effect for third-party consumers:** if you use either overload outside
WALA, please
[let the WALA maintainers know](https://github.com/wala/WALA/issues/new) so
that we do not remove it in a future release.

### Deprecated APIs removed

Deprecated APIs marked for removal since 1.7.2 have now been removed across
WALA's call-graph, Dalvik, Scandroid, Shrike, and IDE utilities. This includes
legacy call-graph helpers and constructors, old Dalvik flag constants, and
superseded taint-analysis and bytecode-optimization APIs, along with other
obsolete compatibility methods and classes. Consumers still using these APIs
should migrate to their replacements.

## Version 1.9.0

### Functionality changes

#### `MultiMap.removeAll` now returns an empty set when the key is not present

Previously, `MultiMap.removeAll(k)` would return `null` when `k` was not a key
in the multi-map. Now, it returns an empty set, which is more consistent and
safer.

#### `Assertions.UNREACHABLE` now returns a generic type

The `Assertions.UNREACHABLE()`, `Assertions.UNREACHABLE(String)`, and
`Assertions.UNREACHABLE(Object)` methods now return a generic type `<T>`
instead of `void`. This allows callers to write `return
Assertions.UNREACHABLE(…)`
in methods that return a value, eliminating the previously required pattern of
calling `Assertions.UNREACHABLE()` followed by a separate `return null;` (or
similar unreachable-`return` statement).

**Effect for third-party consumers:**

* Existing call sites that previously wrote:

  ```java
  Assertions.UNREACHABLE("message");
  return null;
  ```

  can now be simplified to:

  ```java
  return Assertions.UNREACHABLE("message");
  ```

* Existing call sites that just call `Assertions.UNREACHABLE()` as a
  statement without a following `return` continue to work unchanged.

#### `DFSDiscoverTimeIterator` and `DFSFinishTimeIterator` no longer extend `ArrayList`

`DFSDiscoverTimeIterator<T>` and `DFSFinishTimeIterator<T>` previously
extended `ArrayList<T>` (in addition to implementing `Iterator<T>`). They
now implement only `Iterator<T>` and `Serializable`, backed by an internal
stack instead of the inherited `ArrayList` storage.

**Effect for third-party consumers:**

* Code that called `ArrayList` or `List` methods on instances of these
  types (e.g. `size()`, `get()`, `contains()`, `add()`) will no longer
  compile.

* Code that declared variables, parameters, or return types as
  `ArrayList<T>` or `List<T>` referencing these iterators will need to be
  updated to use `Iterator<T>` instead.

* Code that only consumed these types via the `Iterator<T>` interface
  (`hasNext()`, `next()`, `forEachRemaining()`) is unaffected.

#### Fourteen `Atom` methods deprecated

The following methods of `com.ibm.wala.core.util.strings.Atom` are now
deprecated (with `@Deprecated(since = "1.9.0")`). They are no longer used
anywhere within WALA itself except by correctness tests, and we do not believe
they are used anywhere outside WALA:

* `arrayDescriptorFromElementDescriptor()`
* `concat(byte, ImmutableByteArray)`
* `contains(byte)`
* `findOrCreate(ImmutableByteArray, int, int)`
* `findOrCreateUtf8Atom(byte[])`
* `isArrayDescriptor()`
* `isArrayDescriptor(ImmutableByteArray)`
* `isClassDescriptor()`
* `isMethodDescriptor()`
* `isReservedMemberName()`
* `left(int)`
* `parseForArrayDimensionality()`
* `parseForArrayElementDescriptor()`
* `parseForInnermostArrayElementDescriptor()`

**Effect for third-party consumers:** if you do use any of these methods
outside WALA, please [let the WALA maintainers
know](https://github.com/wala/WALA/issues/new) so that we don't remove them in a
future release.

#### `com.ibm.wala.util.intset.BitSet` deprecated

`com.ibm.wala.util.intset.BitSet<T>` is now deprecated, marked
`@Deprecated(since = "1.9.0")`. The class has not been used anywhere within
WALA since WALA moved from Subversion to Git in April 2012, and we do not
believe it is used anywhere outside WALA. Use an `IntSet`
type such as `MutableSparseIntSet` or `BitVectorIntSet`, or the read-only
`OrdinalSet<T>`, together with an `OrdinalSetMapping<T>` instead.

**Effect for third-party consumers:** if you do use `BitSet<T>` outside WALA,
please [let the WALA maintainers know](https://github.com/wala/WALA/issues/new)
so that we don't remove it in a future release.

#### Analysis scope files may reference classes and sources packaged in JARs

In an analysis scope file, `classFile` and `sourceFile` entries previously
could only name files that exist on the filesystem.  They now also work when
the named class or source file is a classpath resource, including a resource
packaged inside a JAR.  For example, an entry such as
`Application,Java,classFile,hello/Hello.class` now resolves
`hello/Hello.class` via the classloader, whether it is an unpacked file or an
entry of `hello.jar`.  This is particularly useful when running an analysis
from a single executable JAR whose supporting classes and sources are
included as entries.

#### `Atom` interning is now lock-free

The `Atom` interning dictionary now uses a JCTools `NonBlockingHashMap`
instead of a plain `HashMap`. The interning factories `findOrCreate(byte[])`,
`findOrCreate(ImmutableByteArray)`, and the deprecated
`findOrCreate(ImmutableByteArray, int, int)`, along with
`resetDictionaryForTesting()`, are no longer `synchronized`. The common
"already interned" lookup path is now lock-free, and when two threads race to
intern the same content, `putIfAbsent` ensures that only one canonical `Atom`
instance survives.

**Effect for third-party consumers:** No API changes: `Atom` interning still
guarantees one canonical instance per content, comparable with `==`, and
remains thread-safe. Concurrent interning no longer contends on a class-level
monitor.

#### Many fixpoint-iteration and int-set types are now `final`

A number of heavily used fixpoint-iteration and `int`-set types are now
`final` where subclassing was never intended.  This includes
`BitVectorVariable`, `BooleanVariable`, machine states, points-to-set
variables, etc.  Marking these hot types as `final` gives the JIT more
freedom for devirtualization and inlining along the dataflow/fixpoint fast
path, yielding measurable performance improvements in WALA's own
benchmarks.

**Effect for third-party consumers:** There is no behavioral change, but the
affected classes can no longer be subclassed.  If you have subclassed any of
these types, you will need to restructure your code. The affected types include:

* `com.ibm.wala.analysis.stackMachine.AbstractIntStackMachine.MachineState`
* `com.ibm.wala.cfg.exc.intra.NullPointerState`
* `com.ibm.wala.cfg.exc.intra.ParameterState`
* `com.ibm.wala.dalvik.analysis.typeInference.DalvikTypeVariable`
* `com.ibm.wala.dalvik.ssa.AbstractIntRegisterMachine.MachineState`
* `com.ibm.wala.fixedpoint.impl.AbstractFixedPointSolver.Statement`
* `com.ibm.wala.fixedpoint.impl.BasicNullaryStatement`
* `com.ibm.wala.fixpoint.BasicUnaryStatement`
* `com.ibm.wala.fixpoint.BitVectorVariable`
* `com.ibm.wala.fixpoint.BooleanVariable`
* `com.ibm.wala.ipa.callgraph.propagation.PointsToSetVariable`
* `com.ibm.wala.util.collections.CompoundIntIterator`
* `com.ibm.wala.util.intset.BimodalMutableIntSet`
* `com.ibm.wala.util.intset.EmptyIntSet`
* `com.ibm.wala.util.intset.MutableSharedBitVectorIntSet`
* `com.ibm.wala.util.intset.SemiSparseMutableIntSet`
* `com.ibm.wala.util.intset.TunedMutableSparseIntSet`
* `org.scandroid.prefixtransfer.PrefixVariable`

#### `FileUtil` rewritten in terms of NIO and Guava file APIs

The methods of `com.ibm.wala.util.io.FileUtil` have been reimplemented on top
of `java.nio.file.Files` and Guava's `MoreFiles`, replacing hand-written
buffering, recursion, and whole-file memory mapping. All public signatures are
unchanged.

The headline fix is `copy`. The old implementation memory-mapped the entire
source file and wrote the resulting `MappedByteBuffer` to the destination. That
mapping was never unmapped, so on Windows the source file stayed locked and
delete/truncate operations against it failed until the mapping was released.
This defect is
[JDK-4724038](https://bugs.openjdk.org/browse/jdk-4724038), reported on
2002-07-31 and closed as "Won't Fix" on 2023-12-06. `copy` now delegates to
`Files.copy`, which never creates a mapping and therefore never holds the source
open, and which uses the JDK's native copy (`copy_file_range`, `sendfile`, or
`clonefile` where the platform offers them) with constant memory use regardless
of file size.

Other changes, all bug fixes rather than performance work:

* `deleteContents` no longer follows symbolic links. It previously recursed
  into symlinked directories because `File.isDirectory()` follows links, which
  meant it deleted the *contents* of whatever a symlink pointed at, and looped
  forever on a symlink cycle. It now delegates to Guava's
  `MoreFiles.deleteDirectoryContents`, which removes the link itself and cannot
  recurse indefinitely.
* `deleteContents` no longer throws `NullPointerException` when a directory
  cannot be listed, and no longer throws `IOException` naming the offending
  path when the argument is not a directory; the latter is now a
  `NotDirectoryException`, which is still an `IOException`.
* `listFiles` and `recurseFiles` no longer silently treat an unlistable
  directory as an empty one. Previously a directory that could not be read
  contributed no entries and no error, so for example
  `WalaProperties.getJars()` could return a quietly incomplete classpath; both
  now throw `UncheckedIOException`.
* `listFiles` and `recurseFiles` no longer follow symlinked directories while
  recursing.

The remaining methods were simplified without behavioral changes:

* `readBytes` uses `InputStream.readAllBytes()`,
* `writeFile` uses `Files.writeString`,
* `createFile` uses `MoreFiles.createParentDirectories` / `Files.createFile`,
  and
* `recurseFiles` uses `Files.walk`.

**Effect for third-party consumers:** `deleteContents` deletes as much as it
can and reports every failure at the end as one `IOException` with the
individual failures as suppressed exceptions, where it previously stopped at
the first error. It also relies on `SecureDirectoryStream` where the platform
provides one, so a directory swapped for a symlink between the check and the
read cannot redirect the delete outside the tree. On a file system that
supports symlinks but not `SecureDirectoryStream`, it now throws
`InsecureRecursiveDeleteException` rather than deleting, since `FileUtil` does
not opt out of that check.

`copy` additionally differs from the old implementation in two edge cases, both
of which are improvements. If the source names a directory, it now creates an
empty directory at the destination where it previously threw `IOException`. If
source and destination are the same file, it is now a no-op, where it previously
truncated the file. Callers that relied on either old failure mode should check
explicitly.

`readBytes` retains the same ~2 GB limit, since both it and `readAllBytes` are
bounded by the maximum size of a Java array.

### Dependency changes

#### `:core` now depends on `jctools-core`

The `:core` module now declares `org.jctools:jctools-core:4.0.6` as an
`implementation`-scope dependency. JCTools provides the lock-free
`NonBlockingHashMap` used by `Atom` interning.

**Effect for third-party consumers:** The `:core` module now receives
`jctools-core` on its runtime classpath. Consumers who run WALA from a
manually assembled classpath must include `jctools-core` on it, or `Atom`
interning will fail at runtime with a `NoClassDefFoundError`.

## Version 1.8.0

### Functionality changes

WALA now requires Java 17+ JVM to run, hence the bump to version 1.8.0.
Beyond this change, there have been various cleanups and bug fixes.

#### Key pull requests

* Require Java 17+ across all of WALA by @liblit in
  [#1904](https://github.com/wala/WALA/pull/1904)
* perf(dominators): empty bucket while iterating in step 2 by @toxamin in
  [#1897](https://github.com/wala/WALA/pull/1897)
* Gate PropagationSystem's implicit-key debug dump under `DEBUG` by @khatchad
  in [#1934](https://github.com/wala/WALA/pull/1934)
* Deprecate the unused `options` parameter on `Language.getFakeRootMethod` by
  @khatchad in [#1933](https://github.com/wala/WALA/pull/1933)
* Convert many classes to Java 16+ records by @liblit in
  [#1932](https://github.com/wala/WALA/pull/1932)
* Deprecate `Iterator2List` and `Iterator2Set` by @liblit in
  [#1950](https://github.com/wala/WALA/pull/1950)
* Register summary-modeled class shells before CHA build (#1957) by @khatchad
  in [#1958](https://github.com/wala/WALA/pull/1958)
* Expose a summary class shell's own methods by @khatchad in
  [#1962](https://github.com/wala/WALA/pull/1962)
* Fix `Language`/`JavaLanguage` initialization deadlock by @liblit in
  [#1966](https://github.com/wala/WALA/pull/1966)
* Keep summary parameter names that begin with "arg" by @khatchad in
  [#1972](https://github.com/wala/WALA/pull/1972)

**Full Changelog**:
[v1.7.2...v1.8.0](https://github.com/wala/WALA/compare/v1.7.2...v1.8.0)

### Dependency changes

#### `:core` and `:util` now declare Guava as `implementation`-scope dependencies

Guava (`com.google.guava:guava`) is now declared as an `implementation`-scope
dependency in the `:core` and `:util` subprojects.

**Effect for third-party consumers:** The `:core` and `:util` modules now
receive Guava on their runtime classpaths. This is the same Guava dependency
already used by the `:cast`, `:dalvik`, and `:scandroid` modules.

#### JSpecify 1.0.0 promoted to `api` scope project-wide

JSpecify (`org.jspecify:jspecify:1.0.0`) is now declared as an `api`-scope
(transitive) dependency in every WALA subproject that exports annotated APIs:
`:cast`, `:cast:java:ecj`, `:cast:js`, `:cast:js:html:nu_validator`,
`:cast:js:nodejs`, `:cast:js:rhino`, `:core`, `:dalvik`, `:ide`, `:ide:jdt`,
`:scandroid`, and `:shrike`. In `:ide` the dependency was also promoted from
`implementation` to `api`.

**Effect for third-party consumers:** Any project depending on those WALA
modules will receive `org.jspecify:jspecify:1.0.0` on its compile and runtime
classpaths automatically, matching [JSpecify's recommendation that the
annotations library be an API dependency whenever the annotations appear in
exported API surfaces](https://jspecify.dev/docs/using/#gradle).

### API changes

#### `Iterator2List` and `Iterator2Set` deprecated for removal

The classes `Iterator2List` and `Iterator2Set`, along with all their methods
and constructors, are deprecated for removal.

The static methods `Iterator2Collection.toList(Iterator)` and
`Iterator2Collection.toSet(Iterator)` are retained but now return plain
`List<T>` and `Set<T>` respectively instead of `Iterator2List<T>` and
`Iterator2Set<T>` wrappers.

**Effect for third-party consumers:**

* Code that uses `Iterator2List<T>` or `Iterator2Set<T>` as variable types,
  method parameters, or return types should be migrated to `List<T>` or
  `Set<T>` instead.

* Code that calls `Iterator2Collection.toList(...)` or
  `Iterator2Collection.toSet(...)` continues to work, but may need to
  update type declarations if they were explicitly typed as
  `Iterator2List<T>` or `Iterator2Set<T>`.

#### `Language.getFakeRootMethod` no longer takes `AnalysisOptions`

`Language.getFakeRootMethod(IClassHierarchy, IAnalysisCacheView)` is now the
implemented method. The previous
`getFakeRootMethod(IClassHierarchy, AnalysisOptions, IAnalysisCacheView)`
overload is retained as a `@Deprecated(forRemoval = true, since = "1.8.0")`
default that delegates to it and ignores the unused `options` argument. The
`AstCallGraph.ScriptFakeRoot` and `CrossLanguageCallGraph.CrossLanguageFakeRoot`
constructors that take an unused `AnalysisOptions` are deprecated the same way.

**Effect for third-party consumers:** Classes that implement `Language`
directly must implement the new two-argument `getFakeRootMethod`; the
three-argument form is no longer abstract. Callers of the deprecated overload,
or of the deprecated fake-root constructors, should drop the `AnalysisOptions`
argument before the deprecated members are removed in a future release.

#### Class-to-record conversions

Several public classes have been converted to Java 16+ `record` classes. As a
result, the implicitly-defined record accessor methods use the uncapitalized
field name (e.g., `type()` instead of `getType()`). Deprecated backward-
compatibility bridge methods (`getXyz()`) that delegate to the new accessors
have been provided for each affected record, annotated with
`@Deprecated(forRemoval = true, since = "1.8.0")`.

##### Affected types and their renamed accessors

<!-- markdownlint-disable MD013 -->
| Type | Old accessor | New accessor |
|-|-|-|
| `AllocationSite` | `getMethod()`, `getSite()`, `getConcreteType()` | `method()`, `site()`, `concreteType()`                    |
| `AllocationString` | `getAllocationSites()` | `allocationSites()`                                       |
| `CallGraphResult` | `getCallGraph()`, `getPointerAnalysis()`, `getFlowGraph()` | `callGraph()`, `pointerAnalysis()`, `flowGraph()`         |
| `ClassLoaderReference` | `getName()`, `getLanguage()`, `getParent()` | `name()`, `language()`, `parent()`                        |
| `ColoredVertices` | `isFullColoring()`, `getColors()`, `getNumColors()` | `fullColoring()`, `colors()`, `numColors()`               |
| `ConcreteTypeKey` | `getType()`, `getConcreteType()` | `type()`                                                  |
| `DomainElement` | direct field access `codeElement`, `taintSource` | `codeElement()`, `taintSource()`                          |
| `FilteredException` | `getException()` | `exception()`                                             |
| `FilteredPointerKey.SingleClassFilter` | `getConcreteType()` | `concreteType()`                                          |
| `GlobalObjectKey` | `getConcreteType()` | `concreteType()`                                          |
| `InstanceKey` (interface) | `getConcreteType()` | `concreteType()`                                          |
| `InstructionByIIndexWrapper` | `getInstruction()` | `instruction()`                                           |
| `IntPair` | `getX()`, `getY()` | `x()`, `y()`                                              |
| `JavaTypeContext` | `getType()` | `type()`                                                  |
| `MemoryAccess` | `getInstructionIndex()`, `getNode()` | `instructionIndex()`, `node()`                            |
| `MethodNamePattern` | `getDescriptor()`, `getClassName()`, `getMemberName()` | `descriptor()`, `className()`, `memberName()`             |
| `PointerKeyAndCallSite` | `getKey()`, `getCallSiteRef()` | `key()`, `callSiteRef()`                                  |
| `ReferenceToken` | `getKind()`, `getClassName()`, `getElementName()`, `getDescriptor()` | `kind()`, `className()`, `elementName()`, `descriptor()`  |
| `Selector` | `getName()`, `getDescriptor()` | `name()`, `descriptor()`                                  |
| `StackMapConstants.StackMapFrame` | `getFrameType()`, `getOffset()`, `getLocalTypes()`, `getStackTypes()` | `frameType()`, `offset()`, `localTypes()`, `stackTypes()` |
| `Weight` | `getType()`, `getNumber()` | `type()`, `number()`                                      |
<!-- markdownlint-enable MD013 -->

**Migration:** replace calls to the old `getXyz()` accessors with the new
`xyz()` record accessors. The deprecated bridge methods will be removed in a
future release.
