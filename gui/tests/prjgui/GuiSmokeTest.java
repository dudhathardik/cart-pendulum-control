package prjgui;

import com.fazecast.jSerialComm.SerialPort;
import info.monitorenter.gui.chart.Chart2D;
import info.monitorenter.gui.chart.ITrace2D;
import info.monitorenter.gui.chart.traces.Trace2DSimple;
import javax.swing.SwingUtilities;

/** Class loading and actual chart construction; never opens a serial port. */
public final class GuiSmokeTest {
    public static void main(String[] args) throws Exception {
        Class.forName("prjgui.FpgaCtrlF");
        Class.forName("prjgui.SerialNetw");
        if (!SerialPort.class.getName().endsWith("SerialPort")) throw new AssertionError();
        SwingUtilities.invokeAndWait(() -> {
            Chart2D chart = new Chart2D();
            ITrace2D trace = new Trace2DSimple();
            chart.addTrace(trace);
            trace.addPoint(0.0, 0.0);
            trace.addPoint(1.0, 2.0);
            if (trace.getSize() != 2) throw new AssertionError("Chart data lost");
            chart.destroy();
        });
        System.out.println("GUI smoke test passed: classes and chart loaded; no serial port opened.");
    }
}
