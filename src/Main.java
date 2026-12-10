import java.awt.GraphicsEnvironment;

import relieflink.gui.ReliefLinkApp;

/* Entry point for Visual Studio Code and other editors. */
public class Main {
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("ReliefLink requires a graphical desktop environment to open its Swing portal.");
            System.out.println("Run it on a local machine or in a desktop-enabled IDE session.");
            return;
        }
        ReliefLinkApp.main(args);
    }
}
