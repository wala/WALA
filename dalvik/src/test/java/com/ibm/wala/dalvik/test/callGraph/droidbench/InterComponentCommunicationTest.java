package com.ibm.wala.dalvik.test.callGraph.droidbench;

import com.ibm.wala.dalvik.test.callGraph.DroidBenchCGTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;

public class InterComponentCommunicationTest extends DroidBenchCGTest {

  static Stream<Named<TestParameters>> generateData() {
    return DroidBenchCGTest.generateData("InterComponentCommunication");
  }
}
