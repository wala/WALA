package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.LongSetConditions.sameValueAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import com.google.common.base.Preconditions;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.net.URLClassLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated("Sets the factory system property during class initialization")
class LongSetUtilTest {
  @Test
  void configuredFactoryWithPackageAccessCanCreateSetsDuringConstruction() throws Exception {
    assertDefaultFactory(ReentrantFactory.class, ReentrantFactory.class);
  }

  @Test
  void failingFactoryRestoresTheBuiltInFactory() throws Exception {
    assertDefaultFactory(FailingFactory.class, MutableSparseLongSetFactory.class);
  }

  @Test
  void diffOfSparseSetsAcceptsNullFactory() {
    LongSet left = new SparseLongSet(new long[] {3, 7});
    LongSet right = SparseLongSet.singleton(7);

    assertThat(LongSetUtil.diff(left, right, null)).is(sameValueAs(SparseLongSet.singleton(3)));
  }

  @Test
  void diffOfGeneralSetsComputesTheDifference() {
    LongSet left = new SparseLongSet(new long[] {3, 7});
    LongSet right = asGeneralLongSet(SparseLongSet.singleton(7));

    assertThat(LongSetUtil.diff(left, right, new MutableSparseLongSetFactory()))
        .is(sameValueAs(SparseLongSet.singleton(3)));
  }

  @Test
  void diffOfGeneralSetsRequiresAFactory() {
    LongSet left = new SparseLongSet(new long[] {3, 7});
    LongSet right = asGeneralLongSet(SparseLongSet.singleton(7));

    assertThatNullPointerException().isThrownBy(() -> LongSetUtil.diff(left, right, null));
  }

  private static LongSet asGeneralLongSet(LongSet delegate) {
    return (LongSet)
        Proxy.newProxyInstance(
            LongSet.class.getClassLoader(),
            new Class<?>[] {LongSet.class},
            (proxy, method, args) -> method.invoke(delegate, args));
  }

  private static void assertDefaultFactory(
      Class<? extends MutableLongSetFactory> configuredFactory,
      Class<? extends MutableLongSetFactory> expectedFactory)
      throws Exception {
    URL[] classPath = {
      LongSetUtil.class.getProtectionDomain().getCodeSource().getLocation(),
      configuredFactory.getProtectionDomain().getCodeSource().getLocation(),
      Preconditions.class.getProtectionDomain().getCodeSource().getLocation()
    };
    String property = LongSetUtil.INT_SET_FACTORY_CONFIG_PROPERTY_NAME;
    String previousValue = System.setProperty(property, configuredFactory.getName());
    try (URLClassLoader loader =
        new URLClassLoader(classPath, ClassLoader.getPlatformClassLoader())) {
      Class<?> longSetUtil = Class.forName(LongSetUtil.class.getName(), true, loader);
      Object factory = longSetUtil.getMethod("getDefaultLongSetFactory").invoke(null);
      Class<?> expected = Class.forName(expectedFactory.getName(), false, loader);
      assertThat(factory).isExactlyInstanceOf(expected);
    } finally {
      if (previousValue == null) {
        System.clearProperty(property);
      } else {
        System.setProperty(property, previousValue);
      }
    }
  }

  public static final class ReentrantFactory extends MutableSparseLongSetFactory {
    ReentrantFactory() {
      LongSetUtil.make();
    }
  }

  public static final class FailingFactory extends MutableSparseLongSetFactory {
    public FailingFactory() {
      LongSetUtil.setDefaultLongSetFactory(this);
      throw new IllegalStateException("factory constructor failed");
    }
  }
}
