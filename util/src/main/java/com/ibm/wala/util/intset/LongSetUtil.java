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
import static java.util.Objects.requireNonNull;

import com.ibm.wala.util.debug.Assertions;
import com.ibm.wala.util.debug.UnimplementedError;
import org.jspecify.annotations.Nullable;

/** Utilities for dealing with LongSets */
public class LongSetUtil {

  public static final String INT_SET_FACTORY_CONFIG_PROPERTY_NAME =
      "com.ibm.wala.mutableLongSetFactory";

  private static MutableLongSetFactory defaultLongSetFactory;

  static {
    MutableLongSetFactory fallbackFactory = new MutableSparseLongSetFactory();
    // A configured factory can call LongSetUtil while this class is initializing.
    defaultLongSetFactory = fallbackFactory;
    String factoryClassName = System.getProperty(INT_SET_FACTORY_CONFIG_PROPERTY_NAME);
    if (factoryClassName != null) {
      try {
        defaultLongSetFactory =
            Class.forName(factoryClassName)
                .asSubclass(MutableLongSetFactory.class)
                .getDeclaredConstructor()
                .newInstance();
      } catch (Exception e) {
        System.err.println("Cannot use long set factory " + factoryClassName);
        defaultLongSetFactory = fallbackFactory;
      }
    }
  }

  public static MutableLongSet make() {
    return defaultLongSetFactory.make();
  }

  private static final boolean DEBUG = false;

  /**
   * Makes a mutable copy of a sparse long set.
   *
   * @return a new mutable long set containing the same elements as {@code set}
   * @throws UnimplementedError if {@code set} is not a {@link SparseLongSet}
   * @throws IllegalArgumentException if {@code set} is null
   */
  public static MutableLongSet makeMutableCopy(LongSet set)
      throws IllegalArgumentException, UnimplementedError {
    checkArgument(set != null, "set == null");
    if (set instanceof SparseLongSet) {
      return MutableSparseLongSet.make(set);
    } else {
      return Assertions.UNREACHABLE(set.getClass().toString());
    }
  }

  /** Compute the asymmetric difference of two sets, a \ b. */
  public static LongSet diff(LongSet A, LongSet B) {
    checkArgument(A != null, "null A");
    checkArgument(B != null, "null B");
    return diff(A, B, LongSetUtil.getDefaultLongSetFactory());
  }

  private static LongSet defaultSlowDiff(LongSet A, LongSet B, MutableLongSetFactory factory) {
    // TODO: this is slow ... optimize please.
    MutableLongSet result = factory.makeCopy(A);
    if (DEBUG) {
      System.err.println(("initial result " + result + ' ' + result.getClass()));
    }
    for (LongIterator it = B.longIterator(); it.hasNext(); ) {
      long I = it.next();
      result.remove(I);
      if (DEBUG) {
        System.err.println(("removed " + I + " now is " + result));
      }
    }
    if (DEBUG) {
      System.err.println(("return " + result));
    }
    return result;
  }

  /**
   * Computes the asymmetric difference of two sets. Two {@link SparseLongSet} operands use the
   * specialized difference and permit a {@code null} factory.
   *
   * @throws NullPointerException if the general difference requires a factory and {@code factory}
   *     is null
   */
  public static LongSet diff(LongSet A, LongSet B, @Nullable MutableLongSetFactory factory) {
    checkArgument(A != null, "null A");
    checkArgument(B != null, "null B");
    if (A instanceof SparseLongSet longSet && B instanceof SparseLongSet sparseLongSet) {
      return SparseLongSet.diff(longSet, sparseLongSet);
    } else {
      return defaultSlowDiff(A, B, requireNonNull(factory));
    }
  }

  /**
   * Subtract two sets, i.e. a = a \ b.
   *
   * @throws IllegalArgumentException if A == null || B == null
   */
  public static MutableLongSet removeAll(MutableLongSet A, LongSet B)
      throws IllegalArgumentException {
    checkArgument(A != null, "A == null");
    checkArgument(B != null, "B == null");
    for (LongIterator it = B.longIterator(); it.hasNext(); ) {
      long I = it.next();
      A.remove(I);
      if (DEBUG) {
        System.err.println(("removed " + I + " now is " + A));
      }
    }
    if (DEBUG) {
      System.err.println(("return " + A));
    }
    return A;
  }

  /**
   * @return index \in [low,high] s.t. data[index] = key, or -1 if not found
   */
  public static int binarySearch(long[] data, long key, int low, int high)
      throws IllegalArgumentException {
    checkArgument(data != null, "null array");
    if (data.length == 0) {
      return -1;
    }
    if (low <= high && (low < 0 || high < 0)) {
      throw new IllegalArgumentException("can't search negative indices");
    }
    if (high > data.length - 1) {
      high = data.length - 1;
    }
    if (low <= high) {
      int mid = (low + high) / 2;
      long midValue = data[mid];
      if (midValue == key) {
        return mid;
      } else if (midValue > key) {
        return binarySearch(data, key, low, mid - 1);
      } else {
        return binarySearch(data, key, mid + 1, high);
      }
    } else {
      return -1;
    }
  }

  public static MutableLongSetFactory getDefaultLongSetFactory() {
    return defaultLongSetFactory;
  }

  public static void setDefaultLongSetFactory(MutableLongSetFactory defaultLongSetFactory) {
    checkArgument(defaultLongSetFactory != null, "null defaultLongSetFactory");
    LongSetUtil.defaultLongSetFactory = defaultLongSetFactory;
  }

  /**
   * @return a new sparse int set which adds j to s
   * @throws IllegalArgumentException if s == null
   */
  public static LongSet add(LongSet s, int j) throws IllegalArgumentException {
    checkArgument(s != null, "s == null");
    if (s instanceof SparseLongSet sis) {
      return SparseLongSet.add(sis, j);
    } else {
      // really slow. optimize as needed.
      MutableSparseLongSet result = MutableSparseLongSet.make(s);
      result.add(j);
      return result;
    }
  }
}
