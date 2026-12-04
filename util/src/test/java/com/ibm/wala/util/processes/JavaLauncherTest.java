package com.ibm.wala.util.processes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.List;
import java.util.logging.Logger;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated("Changes the java.class.path system property")
class JavaLauncherTest {

  private static final String CLASS_PATH = "java.class.path";

  private @Nullable String previousClasspath;

  @BeforeEach
  void saveClasspath() {
    previousClasspath = System.getProperty(CLASS_PATH);
  }

  @AfterEach
  void restoreClasspath() {
    if (previousClasspath == null) {
      System.clearProperty(CLASS_PATH);
    } else {
      System.setProperty(CLASS_PATH, previousClasspath);
    }
  }

  @Test
  void inheritsClasspathFromSystemProperty() {
    System.setProperty(CLASS_PATH, "parent.jar");
    assertThat(launcher(true).makeClasspath()).isEqualTo("parent.jar");
  }

  @Test
  void inheritsEmptyClasspath() {
    System.setProperty(CLASS_PATH, "");
    assertThat(launcher(true).makeClasspath()).isEmpty();
  }

  @Test
  void requiresClasspathPropertyOnlyWhenInheriting() {
    System.clearProperty(CLASS_PATH);
    assertThatNullPointerException().isThrownBy(launcher(true)::makeClasspath);
    assertThat(launcher(false).makeClasspath()).isEmpty();
  }

  private static JavaLauncher launcher(boolean inheritClasspath) {
    return JavaLauncher.make(
        "", "example.Main", inheritClasspath, List.of(), false, false, Logger.getAnonymousLogger());
  }
}
