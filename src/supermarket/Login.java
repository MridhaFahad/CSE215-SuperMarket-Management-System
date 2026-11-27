package supermarket;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
public final class Login extends JFrame {
    private static final long serialVersionUID=1L;
    public Login(Store store) {
        super("Supermarket | Login"); UI.window(this,440,270);
        JTextField id=new JTextField(); JPasswordField password=new JPasswordField(); JComboBox<String> role=new JComboBox<>(new String[]{"Admin","Seller"});
        JPanel body=new JPanel(new BorderLayout(12,12)); body.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel heading=new JLabel(store.needsAdmin()?"First run: create administrator":"Supermarket Management System",SwingConstants.CENTER); body.add(heading,BorderLayout.NORTH);
        if(store.needsAdmin()){id.setText("admin");id.setEditable(false);role.setEnabled(false);}
        body.add(UI.fields(new String[]{"User ID","Password","Role"},id,password,role),BorderLayout.CENTER);
        JPanel buttons=new JPanel(); JButton login=UI.button(store.needsAdmin()?"Create admin":"Login",this,()->{char[] secret=password.getPassword(); try { if(store.needsAdmin()){store.setupAdmin(secret);dispose();new Login(store).setVisible(true);return;} boolean admin=role.getSelectedIndex()==0; if(!store.authenticate(id.getText(),secret,admin)) throw new IllegalArgumentException("Invalid ID, password or role."); if(admin)new Admin(store).setVisible(true);else new Selling(store,id.getText().trim()).setVisible(true);dispose(); } finally {Arrays.fill(secret,'\0');password.setText("");}}); buttons.add(login); buttons.add(UI.button("Clear",this,()->{if(id.isEditable())id.setText("");password.setText("");})); JCheckBox show=new JCheckBox("Show password"); char echo=password.getEchoChar();show.addActionListener(e->password.setEchoChar(show.isSelected()?'\0':echo));buttons.add(show);body.add(buttons,BorderLayout.SOUTH);setContentPane(body);getRootPane().setDefaultButton(login);
    }
}
