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
package com.ibm.wala.dataflow.graph;

import static com.google.common.base.Preconditions.checkArgument;

import com.ibm.wala.fixpoint.BitVectorVariable;
import com.ibm.wala.fixpoint.UnaryOperator;
import org.jspecify.annotations.Nullable;

/** Operator OUT = IN */
public class BitVectorIdentity extends UnaryOperator<BitVectorVariable> {

  private static final BitVectorIdentity SINGLETON = new BitVectorIdentity();

  public static BitVectorIdentity instance() {
    return SINGLETON;
  }

  private BitVectorIdentity() {}

  // UnaryOperator allows a null lhs for side effects. This override requires a destination.
  @Override
  public byte evaluate(@SuppressWarnings("NullAway") BitVectorVariable lhs, BitVectorVariable rhs)
      throws IllegalArgumentException {
    checkArgument(lhs != null, "lhs cannot be null");

    if (lhs.sameValue(rhs)) {
      return NOT_CHANGED;
    } else {
      lhs.copyState(rhs);
      return CHANGED;
    }
  }

  @Override
  public String toString() {
    return "Id ";
  }

  @Override
  public int hashCode() {
    return 9902;
  }

  @Override
  public boolean equals(@Nullable Object o) {
    return (o instanceof BitVectorIdentity);
  }

  @Override
  public boolean isIdentity() {
    return true;
  }
}
