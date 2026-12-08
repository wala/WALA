package com.ibm.wala.util.intset;

import com.ibm.wala.util.collections.HashSetFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.assertj.core.api.AbstractCollectionAssert;
import org.assertj.core.api.AbstractObjectAssert;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.ObjectAssert;

/** Base class for assertions about {@link IntSet} values. */
public abstract class AbstractIntSetAssert<
        SELF extends AbstractIntSetAssert<SELF, ACTUAL>, ACTUAL extends IntSet>
    extends AbstractObjectAssert<SELF, ACTUAL> {

  protected AbstractIntSetAssert(final ACTUAL actual, final Class<?> selfType) {
    super(actual, selfType);
  }

  private AbstractCollectionAssert<?, Collection<? extends Integer>, Integer, ObjectAssert<Integer>>
      toCollection() {
    isNotNull();
    final Set<Integer> collection = HashSetFactory.make();
    actual.foreach(collection::add);
    return Assertions.assertThat(collection);
  }

  public SELF isEmpty() {
    isNotNull();
    if (!actual.isEmpty()) {
      failWithMessage("\nExpecting that actual `IntSet` is empty but is not.");
    }
    return myself;
  }

  public SELF isNotEmpty() {
    isNotNull();
    if (actual.isEmpty()) {
      failWithMessage("\nExpecting that actual `IntSet` is non-empty but is empty.");
    }
    return myself;
  }

  public SELF containsExactly(int... expectedElements) {
    isNotNull();
    toCollection()
        .containsExactlyInAnyOrderElementsOf(Arrays.stream(expectedElements).boxed().toList());
    return myself;
  }

  public SELF containsExactlyInOrder(int... expectedElements) {
    isNotNull();
    List<Integer> actualElements = new ArrayList<>(actual.size());
    IntIterator iterator = actual.intIterator();
    while (iterator.hasNext()) {
      actualElements.add(iterator.next());
    }
    Assertions.assertThat(actualElements)
        .containsExactlyElementsOf(Arrays.stream(expectedElements).boxed().toList());
    return myself;
  }

  public SELF containsAll(int... expectedElements) {
    isNotNull();
    toCollection().containsAll(Arrays.stream(expectedElements).boxed().toList());
    return myself;
  }

  public SELF contains(int expectedElement) {
    isNotNull();
    if (!actual.contains(expectedElement)) {
      failWithMessage(
          "\nExpecting IntSet <%s> to contain <%d> but it does not.", actual, expectedElement);
    }
    return myself;
  }

  public SELF doesNotContain(int expectedElement) {
    isNotNull();
    if (actual.contains(expectedElement)) {
      failWithMessage(
          "\nExpecting IntSet <%s> not to contain <%d> but it does.", actual, expectedElement);
    }
    return myself;
  }

  public SELF doesNotContainAny(int... elements) {
    isNotNull();
    toCollection().doesNotContainAnyElementsOf(Arrays.stream(elements).boxed().toList());
    return myself;
  }
}
