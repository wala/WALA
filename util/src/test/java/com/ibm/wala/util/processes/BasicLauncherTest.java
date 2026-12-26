package com.ibm.wala.util.processes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class BasicLauncherTest {

  @Test
  void launchRunsTheConfiguredJavaCommand() throws IOException {
    String javaExe = JavaLauncher.defaultJavaExe();
    assumeTrue(
        javaExe.chars().noneMatch(Character::isWhitespace),
        "The string launcher splits executable paths at whitespace");
    var launcher = new BasicLauncher(true, true, Logger.getAnonymousLogger());
    launcher.setCmd(javaExe + " --version");

    assertThat(launcher.launch()).isZero();
    assertThat(launcher.getStdOut()).isNotEmpty();
  }

  @Test
  void launchRejectsAnUnsetCommand() {
    var launcher = new BasicLauncher(false, false, Logger.getAnonymousLogger());

    assertThatIllegalArgumentException()
        .isThrownBy(launcher::launch)
        .withMessage("cmd cannot be null");
  }

  @Test
  void spawnProcessRejectsANullCommand() {
    var launcher = new BasicLauncher(false, false, Logger.getAnonymousLogger());

    assertThatIllegalArgumentException()
        .isThrownBy(() -> launcher.spawnProcess((String) null))
        .withMessage("cmd cannot be null");
  }
}
