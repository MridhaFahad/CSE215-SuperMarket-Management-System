package supermarket;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
final class UI {
    private UI() {}
    interface Action { void run() throws Exception; }
    static JButton button(String text,Component parent,Action action) { JButton b=new JButton(text); b.addActionListener(e->{try { action.run(); } catch(Exception ex) { JOptionPane.showMessageDialog(parent,ex.getMessage(),"Unable to complete action",JOptionPane.ERROR_MESSAGE); }}); return b; }
    static JPanel fields(String[] labels,JComponent... inputs) { JPanel p=new JPanel(new GridLayout(labels.length,2,8,8)); for(int i=0;i<labels.length;i++){p.add(new JLabel(labels[i]));p.add(inputs[i]);} return p; }
    static DefaultTableModel model(String... cols) { return new DefaultTableModel(cols,0) { private static final long serialVersionUID=1L; @Override public boolean isCellEditable(int r,int c){return false;} }; }
    static void window(JFrame f,int w,int h) { f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.setSize(w,h); f.setLocationRelativeTo(null); }
    static boolean confirm(Component p,String msg) { return JOptionPane.showConfirmDialog(p,msg,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION; }
}
