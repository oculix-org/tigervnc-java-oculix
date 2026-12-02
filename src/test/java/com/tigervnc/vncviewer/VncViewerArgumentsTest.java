package com.tigervnc.vncviewer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * #27: an argument of the form {@code <param>=<value>}, without a leading dash, is a parameter,
 * as the usage text says. It used to be taken as the server name. The real server name was then
 * written into the same buffer: it overflowed when it was longer than the parameter, and replaced
 * it silently when it was shorter.
 *
 * <p>The arguments are read in the constructor, before any connection: no server is needed.
 *
 * <p>Two viewers are built in the same JVM, which is itself a check: each construction asks for
 * the viewer parameters to be chained to the global ones
 * ({@code Configuration.enableViewerParams()}), and the second request used to leave that chain
 * pointing at itself, so that the lookup of an unknown name never ended.
 */
class VncViewerArgumentsTest {

  private String scalingFactorBefore;

  @BeforeEach
  void rememberTheScalingFactor() {
    scalingFactorBefore = Parameters.scalingFactor.getValue();
  }

  @AfterEach
  void putTheScalingFactorBack() {
    Parameters.scalingFactor.setParam(scalingFactorBefore);
  }

  @Test
  void aParameterWithoutADashIsSetAndALongerServerNameDoesNotOverflow() {
    String server = "a-host-name-longer-than-the-parameter.invalid::5901";

    VncViewer viewer = new VncViewer(new String[] {"ScalingFactor=60", server});

    assertEquals("60", Parameters.scalingFactor.getValue());
    assertEquals(server, viewer.vncServerName.toString());
  }

  @Test
  void aParameterWithoutADashIsNotLostBeforeAShorterServerName() {
    String server = "x.invalid::1";

    VncViewer viewer = new VncViewer(new String[] {"ScalingFactor=60", server});

    assertEquals("60", Parameters.scalingFactor.getValue());
    assertEquals(server, viewer.vncServerName.toString());
  }
}
