/*
 * Copyright (c) 2002 - 2006 IBM Corporation.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 */
package com.ibm.wala.util.intset;

import static com.google.common.base.Preconditions.checkArgument;
import static com.ibm.wala.util.nullability.NullabilityUtil.castToNonNull;

import com.ibm.wala.util.debug.Assertions;
import com.ibm.wala.util.debug.UnimplementedError;
import java.io.Serial;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;
import java.util.TreeSet;
import org.jspecify.annotations.Nullable;

/** A sparse ordered, duplicate-free, fully-encapsulated set of integers; not necessary mutable */
public class SparseIntSet implements IntSet {

  @Serial private static final long serialVersionUID = 2394141733718319022L;

  private static final int SINGLETON_CACHE_SIZE = 5000;

  private static final SparseIntSet[] singletonCache = new SparseIntSet[SINGLETON_CACHE_SIZE];

  static {
    for (int i = 0; i < SINGLETON_CACHE_SIZE; i++) {
      singletonCache[i] = new SparseIntSet(new int[] {i});
    }
  }

  // TODO: I'm not thrilled with exposing these to subclasses, but
  // it seems expedient for now.
  /** The backing array. An empty set may have no backing array. */
  protected int @Nullable [] elements;

  /** The number of entries in the backing store that are valid. */
  protected int size = 0;

  protected SparseIntSet(int size) {
    elements = new int[size];
    this.size = size;
  }

  /**
   * Subclasses should use this with extreme care. Do not allow the backing array to escape
   * elsewhere.
   */
  protected SparseIntSet(int[] backingArray) {
    checkArgument(backingArray != null, "backingArray is null");
    elements = backingArray;
    this.size = backingArray.length;
  }

  /** Subclasses should use this with extreme care. */
  public SparseIntSet() {
    elements = null;
    this.size = 0;
  }

  protected SparseIntSet(SparseIntSet S) {
    cloneState(S);
  }

  private void cloneState(SparseIntSet S) {
    if (S.elements != null) {
      elements = S.elements.clone();
    } else {
      elements = null;
    }
    this.size = S.size;
  }

  public SparseIntSet(IntSet S) throws IllegalArgumentException {
    checkArgument(S != null, "S == null");
    if (S instanceof SparseIntSet sparseIntSet) {
      cloneState(sparseIntSet);
    } else {
      int[] newElements = new int[S.size()];
      S.foreach(
          new IntSetAction() {
            private int index = 0;

            @Override
            public void act(int i) {
              newElements[index++] = i;
            }
          });
      elements = newElements;
      size = newElements.length;
    }
  }

  /** Does this set contain value x? */
  @Override
  public final boolean contains(int x) {
    if (elements == null) {
      return false;
    }
    return IntSetUtil.binarySearch(elements, x, 0, size - 1) >= 0;
  }

  /**
   * @return index i s.t. elements[i] == x, or -1 if not found.
   */
  public final int getIndex(int x) {
    if (elements == null) {
      return -1;
    }
    return IntSetUtil.binarySearch(elements, x, 0, size - 1);
  }

  @Override
  public final int size() {
    return size;
  }

  @Override
  public final boolean isEmpty() {
    return size == 0;
  }

  public final int elementAt(int idx) throws NoSuchElementException {
    if (idx < 0) {
      throw new IllegalArgumentException("invalid idx: " + idx);
    }
    if (elements == null || idx >= size) {
      throw new NoSuchElementException("Index: " + idx);
    }
    return elements[idx];
  }

  private boolean sameValueInternal(SparseIntSet that) {
    if (size != that.size) {
      return false;
    }
    if (size == 0) {
      return true;
    }
    int[] left = castToNonNull(elements);
    int[] right = castToNonNull(that.elements);
    for (int i = 0; i < size; i++) {
      if (left[i] != right[i]) {
        return false;
      }
    }
    return true;
  }

  @Override
  public boolean sameValue(IntSet that) throws IllegalArgumentException, UnimplementedError {
    checkArgument(that != null, "that == null");
    if (that instanceof SparseIntSet sparseIntSet) {
      return sameValueInternal(sparseIntSet);
    } else if (that instanceof BimodalMutableIntSet) {
      return that.sameValue(this);
    } else if (that instanceof BitVectorIntSet) {
      return that.sameValue(this);
    } else if (that instanceof MutableSharedBitVectorIntSet mutableSharedBitVectorIntSet) {
      return sameValue(mutableSharedBitVectorIntSet.makeSparseCopy());
    } else {
      return Assertions.UNREACHABLE(that.getClass().toString());
    }
  }

  /**
   * @return true iff {@code this} is a subset of {@code that}.
   *     <p>Faster than: {@code this.diff(that) == EMPTY}.
   */
  private boolean isSubsetInternal(SparseIntSet that) {

    if (elements == null) return true;
    if (that.elements == null) return false;
    if (this.equals(that)) return true;
    if (this.sameValue(that)) {
      return true;
    }

    int[] ar = this.elements;
    int ai = 0;
    int al = size;
    int[] br = that.elements;
    int bi = 0;
    int bl = that.size;

    while (ai < al && bi < bl) {
      int cmp = (ar[ai] - br[bi]);
      // (fail when element only found in 'a')
      if (cmp > 0) { // a greater
        bi++;
      } else if (cmp < 0) { // b greater
        return false;
      } else {
        ai++;
        bi++;
      }
    }
    if (bi == bl && ai < al) {
      // we ran off the end of b without finding an a
      return false;
    }

    return true;
  }

  /** Compute the asymmetric difference of two sets, a \ b. */
  public static SparseIntSet diff(SparseIntSet A, SparseIntSet B) {
    return new SparseIntSet(diffInternal(A, B));
  }

  public static int[] diffInternal(SparseIntSet A, SparseIntSet B) {
    checkArgument(A != null, "A is null");
    checkArgument(B != null, "B is null");
    if (A.isEmpty()) {
      return new int[0];
    }
    int[] ar = castToNonNull(A.elements);
    if (B.isEmpty()) {
      int[] newElts = new int[A.size];
      System.arraycopy(ar, 0, newElts, 0, A.size);
      return newElts;
    } else if (A.equals(B)) {
      return new int[0];
    } else if (A.sameValue(B)) {
      return new int[0];
    }

    int ai = 0;
    int al = A.size;
    int[] br = castToNonNull(B.elements);
    int bi = 0;
    int bl = B.size;
    int[] cr = new int[al];
    // allocate enough (i.e. too much)
    int ci = 0;

    while (ai < al && bi < bl) {
      int cmp = (ar[ai] - br[bi]);

      // (accept element when only found in 'a')
      if (cmp > 0) { // a greater
        bi++;
      } else if (cmp < 0) { // b greater
        cr[ci++] = ar[ai];
        ai++;
      } else {
        ai++;
        bi++;
      }
    }

    // append a's tail if any
    if (ai < al) {
      int tail = al - ai;
      System.arraycopy(ar, ai, cr, ci, tail);
      ci += tail;
    }

    // now compact cr to 'just enough'
    ar = new int[ci];
    System.arraycopy(cr, 0, ar, 0, ci); // ar := cr
    return ar;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder(6 * size);
    sb.append("{ ");
    if (elements != null) {
      for (int ii = 0; ii < size; ii++) {
        sb.append(elements[ii]);
        sb.append(' ');
      }
    }
    sb.append('}');
    return sb.toString();
  }

  /**
   * Reverse of toString(): "{2,3}" -&gt; [2,3]
   *
   * @throws IllegalArgumentException if str is null
   */
  public static int[] parseIntArray(String str) {
    checkArgument(str != null, "str is null");
    int len = str.length();
    if (len == 0 || str.charAt(0) != '{' || str.charAt(len - 1) != '}') {
      throw new IllegalArgumentException(str);
    }
    str = str.substring(1, len - 1);
    StringTokenizer tok = new StringTokenizer(str, " ,");

    // XXX not very efficient:
    TreeSet<Integer> set = new TreeSet<>();
    while (tok.hasMoreTokens()) {
      set.add(Integer.decode(tok.nextToken()));
    }
    int[] result = new int[set.size()];
    int i = 0;
    for (Integer I : set) {
      result[i++] = I;
    }
    return result;
  }

  public static SparseIntSet singleton(int i) {
    if (i >= 0 && i < SINGLETON_CACHE_SIZE) {
      return singletonCache[i];
    } else {
      return new SparseIntSet(new int[] {i});
    }
  }

  public static SparseIntSet pair(int i, int j) {
    if (i == j) {
      return SparseIntSet.singleton(i);
    }
    if (j > i) {
      return new SparseIntSet(new int[] {i, j});
    } else {
      return new SparseIntSet(new int[] {j, i});
    }
  }

  @Override
  public IntSet intersection(IntSet that) {
    checkArgument(that != null, "that == null");
    if (that instanceof SparseIntSet sparseIntSet) {
      MutableSparseIntSet temp = MutableSparseIntSet.make(this);
      temp.intersectWith(sparseIntSet);
      return temp;
    } else if (that instanceof BitVectorIntSet bitVectorIntSet) {
      SparseIntSet s = bitVectorIntSet.toSparseIntSet();
      MutableSparseIntSet temp = MutableSparseIntSet.make(this);
      temp.intersectWith(s);
      return temp;
    } else if (that instanceof MutableSharedBitVectorIntSet) {
      MutableSparseIntSet temp = MutableSparseIntSet.make(this);
      temp.intersectWith(that);
      return temp;
    } else {
      // this is really slow. optimize as needed.
      MutableSparseIntSet temp = MutableSparseIntSet.makeEmpty();
      for (IntIterator it = intIterator(); it.hasNext(); ) {
        int x = it.next();
        if (that.contains(x)) {
          temp.add(x);
        }
      }
      return temp;
    }
  }

  @Override
  public IntSet union(IntSet that) {
    MutableSparseIntSet temp = new MutableSparseIntSet();
    temp.addAll(this);
    temp.addAll(that);

    return temp;
  }

  @Override
  public IntIterator intIterator() {
    return new IntIterator() {
      int i = 0;

      @Override
      public boolean hasNext() {
        return (i < size);
      }

      @Override
      public int next() throws NoSuchElementException {
        if (elements == null || i >= size) {
          throw new NoSuchElementException();
        }
        return elements[i++];
      }
    };
  }

  /**
   * @return the largest element in the set
   */
  @Override
  public final int max() throws IllegalStateException {
    if (elements == null) {
      throw new IllegalStateException("Illegal to ask max() on an empty int set");
    }
    return (size > 0) ? elements[size - 1] : -1;
  }

  @Override
  public void foreach(IntSetAction action) {
    checkArgument(action != null, "null action");
    if (elements != null) {
      for (int i = 0; i < size; i++) action.act(elements[i]);
    }
  }

  /**
   * @see IntSet#foreachExcluding(IntSet, IntSetAction)
   */
  @Override
  public void foreachExcluding(IntSet X, IntSetAction action) {
    checkArgument(action != null, "null action");
    if (elements == null) {
      return;
    }
    for (int i = 0; i < size; i++) {
      if (!X.contains(elements[i])) {
        action.act(elements[i]);
      }
    }
  }

  /**
   * @return a new sparse int set which adds j to s
   * @throws IllegalArgumentException if s is null
   */
  public static SparseIntSet add(SparseIntSet s, int j) {

    checkArgument(s != null, "s is null");
    if (s.elements == null) {
      return SparseIntSet.singleton(j);
    }
    int[] resultElements = new int[s.size + 1];
    SparseIntSet result = new SparseIntSet(resultElements);
    int k = 0;
    int m = 0;
    while (k < s.size && s.elements[k] < j) {
      resultElements[k++] = s.elements[m++];
    }
    if (k == s.size) {
      resultElements[k] = j;
    } else {
      if (s.elements[k] == j) {
        result.size--;
      } else {
        resultElements[k++] = j;
      }
      while (k < result.size) {
        resultElements[k++] = s.elements[m++];
      }
    }
    return result;
  }

  @Override
  public boolean isSubset(@Nullable IntSet that) {
    checkArgument(that != null, "null that");
    if (that instanceof SparseIntSet sparseIntSet) {
      return isSubsetInternal(sparseIntSet);
    } else if (that instanceof BitVectorIntSet bitVectorIntSet) {
      return isSubsetInternal(bitVectorIntSet);
    } else {
      // really slow. optimize as needed.
      for (IntIterator it = intIterator(); it.hasNext(); ) {
        if (!that.contains(it.next())) {
          return false;
        }
      }
      return true;
    }
  }

  private boolean isSubsetInternal(BitVectorIntSet set) {
    if (elements == null) {
      return true;
    }
    for (int i = 0; i < size; i++) {
      if (!set.contains(elements[i])) {
        return false;
      }
    }
    return true;
  }

  @Override
  public boolean containsAny(IntSet set) {
    if (set instanceof SparseIntSet sparseIntSet) {
      return containsAny(sparseIntSet);
    } else if (set instanceof BimodalMutableIntSet) {
      return set.containsAny(this);
    } else {
      if (elements == null) {
        return false;
      }
      for (int i = 0; i < size; i++) {
        if (set.contains(elements[i])) {
          return true;
        }
      }
      return false;
    }
  }

  public boolean containsAny(SparseIntSet set) throws IllegalArgumentException {
    checkArgument(set != null, "set == null");
    if (elements == null || set.elements == null) {
      return false;
    }
    int i = 0;
    for (int j = 0; j < set.size; j++) {
      int x = set.elements[j];
      while (i < size && elements[i] < x) {
        i++;
      }
      if (i == size) {
        return false;
      } else if (elements[i] == x) {
        return true;
      }
    }
    return false;
  }

  /**
   * @return contents as an int[]
   */
  public int[] toIntArray() {
    int[] result = new int[size];
    if (size > 0) {
      System.arraycopy(castToNonNull(elements), 0, result, 0, size);
    }
    return result;
  }
}
