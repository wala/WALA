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
package com.ibm.wala.fixpoint;

import static com.google.common.base.Preconditions.checkArgument;

import org.jspecify.annotations.Nullable;

/** Operator U(n) = true */
public final class TrueOperator extends UnaryOperator<BooleanVariable> {

  private static final TrueOperator SINGLETON = new TrueOperator();

  public static TrueOperator instance() {
    return TrueOperator.SINGLETON;
  }

  private TrueOperator() {}

  // UnaryOperator allows a null lhs for side effects. This override requires a destination.
  @Override
  public byte evaluate(@SuppressWarnings("NullAway") BooleanVariable lhs, BooleanVariable rhs)
      throws IllegalArgumentException {
    checkArgument(lhs != null, "lhs == null");
    if (lhs.getValue()) {
      return NOT_CHANGED;
    } else {
      lhs.set(true);
      return CHANGED;
    }
  }

  @Override
  public String toString() {
    return "TRUE";
  }

  @Override
  public int hashCode() {
    return 9889;
  }

  @Override
  public boolean equals(@Nullable Object o) {
    return (o instanceof TrueOperator);
  }
}
