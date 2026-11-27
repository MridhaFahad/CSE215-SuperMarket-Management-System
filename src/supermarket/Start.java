package supermarket;
import javax.swing.*;
import java.nio.file.Paths;
public final class Start {
    private Start() {}
    public static void main(String[] args) { SwingUtilities.invokeLater(()->{try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); Store store=new Store(Paths.get("data")); new Login(store).setVisible(true); } catch(Exception e) { JOptionPane.showMessageDialog(null,e.getMessage(),"Startup error",JOptionPane.ERROR_MESSAGE); }}); }
}
