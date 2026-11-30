package com.ibm.wala.util.intset;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.base.Preconditions;
import java.net.URL;
import java.net.URLClassLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated("Sets the factory system property during class initialization")
class IntSetUtilTest {
  @Test
  void configuredFactoryCanCreateSetsDuringConstruction() throws Exception {
    assertDefaultFactory(ReentrantFactory.class, ReentrantFactory.class);
  }

  @Test
  void failingFactoryRestoresTheBuiltInFactory() throws Exception {
    assertDefaultFactory(FailingFactory.class, MutableSharedBitVectorIntSetFactory.class);
  }

  private static void assertDefaultFactory(
      Class<? extends MutableIntSetFactory<?>> configuredFactory,
      Class<? extends MutableIntSetFactory<?>> expectedFactory)
      throws Exception {
    URL[] classPath = {
      IntSetUtil.class.getProtectionDomain().getCodeSource().getLocation(),
      configuredFactory.getProtectionDomain().getCodeSource().getLocation(),
      Preconditions.class.getProtectionDomain().getCodeSource().getLocation()
    };
    String property = IntSetUtil.INT_SET_FACTORY_CONFIG_PROPERTY_NAME;
    String previousValue = System.setProperty(property, configuredFactory.getName());
    try (URLClassLoader loader =
        new URLClassLoader(classPath, ClassLoader.getPlatformClassLoader())) {
      Class<?> intSetUtil = Class.forName(IntSetUtil.class.getName(), true, loader);
      Object factory = intSetUtil.getMethod("getDefaultIntSetFactory").invoke(null);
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

  public static final class ReentrantFactory extends MutableSparseIntSetFactory {
    public ReentrantFactory() {
      IntSetUtil.make();
    }
  }

  public static final class FailingFactory extends MutableSparseIntSetFactory {
    public FailingFactory() {
      IntSetUtil.setDefaultIntSetFactory(new MutableSparseIntSetFactory());
      throw new IllegalStateException("factory constructor failed");
    }
  }
}
