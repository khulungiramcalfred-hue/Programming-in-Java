import java.applet.Applet;
import java.awt.Graphics;

/*
 * Legacy applet code. Applets require JDK 8 and appletviewer.
 */
public class BankApplet extends Applet {
    private String accountHolder;
    private String bankName;

    @Override
    public void init() {
        accountHolder = getParameter("accountHolder");
        bankName = getParameter("bankName");
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
    }

    @Override
    public void destroy() {
    }

    @Override
    public void paint(Graphics graphics) {
        graphics.drawString("Account Holder: " +
                (accountHolder == null ? "Not provided" : accountHolder), 30, 30);
        graphics.drawString("Bank Name: " +
                (bankName == null ? "Not provided" : bankName), 30, 50);
    }
}
