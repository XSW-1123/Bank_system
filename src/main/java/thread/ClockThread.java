package thread;

import javax.swing.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClockThread {
    // todo 时钟线程

    private final JLabel label;
    private volatile boolean running = true;
    private Thread thread;

    public ClockThread(JLabel label) {
        this.label = label;
    }

    public void start() {
        thread = new Thread(() -> {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            while (running) {
                SwingUtilities.invokeLater(() -> label.setText(fmt.format(new Date())));
                try { Thread.sleep(1000); }
                catch (InterruptedException ex) { break; }
            }
        }, "clock-thread");
        thread.setDaemon(true);   // 守护线程
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) thread.interrupt();
    }
}