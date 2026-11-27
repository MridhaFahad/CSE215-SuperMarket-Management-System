package supermarket;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
public final class Admin extends JFrame {
    private static final long serialVersionUID=1L;
    private final Store store;
    public Admin(Store store){super("Supermarket | Administration");this.store=store;UI.window(this,950,600);JTabbedPane tabs=new JTabbedPane();tabs.addTab("Products",products());tabs.addTab("Sellers",sellers());add(tabs);add(UI.button("Logout",this,()->{new Login(store).setVisible(true);dispose();}),BorderLayout.SOUTH);}
    private JPanel products(){
        JTextField id=new JTextField(),name=new JTextField(),qty=new JTextField(),price=new JTextField(),cat=new JTextField(); DefaultTableModel m=UI.model("ID","Name","Quantity","Price","Category");JTable t=new JTable(m);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);
        Runnable refresh=()->{m.setRowCount(0);for(ProductManager p:store.products())m.addRow(new Object[]{p.getId(),p.getName(),p.getQty(),p.getPrice(),p.getCat()});};
        Runnable clear=()->{t.clearSelection();id.setEditable(true);for(JTextField f:new JTextField[]{id,name,qty,price,cat})f.setText("");};
        t.getSelectionModel().addListSelectionListener(e->{if(e.getValueIsAdjusting()||t.getSelectedRow()<0)return;int r=t.convertRowIndexToModel(t.getSelectedRow());JTextField[] fs={id,name,qty,price,cat};for(int i=0;i<fs.length;i++)fs[i].setText(m.getValueAt(r,i).toString());id.setEditable(false);});
        JPanel buttons=new JPanel();for(boolean update:new boolean[]{false,true})buttons.add(UI.button(update?"Update":"Add",this,()->{store.putProduct(id.getText(),name.getText(),qty.getText(),price.getText(),cat.getText(),update);refresh.run();clear.run();}));buttons.add(UI.button("Delete",this,()->{if(UI.confirm(this,"Delete selected product?")){store.deleteProduct(id.getText().trim());refresh.run();clear.run();}}));buttons.add(UI.button("Clear",this,clear::run));refresh.run();return layout(UI.fields(new String[]{"Product ID","Name","Quantity","Price","Category"},id,name,qty,price,cat),buttons,t);
    }
    private JPanel sellers(){
        JTextField id=new JTextField(),name=new JTextField();JPasswordField pass=new JPasswordField();JComboBox<String> gender=new JComboBox<>(new String[]{"Male","Female","Other","Not specified"});DefaultTableModel m=UI.model("ID","Name","Gender");JTable t=new JTable(m);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);
        Runnable refresh=()->{m.setRowCount(0);for(SellerManager s:store.sellers())m.addRow(new Object[]{s.getId(),s.getName(),s.getSGender()});};Runnable clear=()->{t.clearSelection();id.setEditable(true);id.setText("");name.setText("");pass.setText("");gender.setSelectedIndex(0);};
        t.getSelectionModel().addListSelectionListener(e->{if(e.getValueIsAdjusting()||t.getSelectedRow()<0)return;int r=t.convertRowIndexToModel(t.getSelectedRow());id.setText(m.getValueAt(r,0).toString());id.setEditable(false);name.setText(m.getValueAt(r,1).toString());gender.setSelectedItem(m.getValueAt(r,2));pass.setText("");});
        JPanel buttons=new JPanel();for(boolean update:new boolean[]{false,true})buttons.add(UI.button(update?"Update":"Add",this,()->{char[] secret=pass.getPassword();try{store.putSeller(id.getText(),name.getText(),secret,(String)gender.getSelectedItem(),update);refresh.run();clear.run();}finally{Arrays.fill(secret,'\0');pass.setText("");}}));buttons.add(UI.button("Delete",this,()->{if(UI.confirm(this,"Delete selected seller?")){store.deleteSeller(id.getText().trim());refresh.run();clear.run();}}));buttons.add(UI.button("Clear",this,clear::run));refresh.run();return layout(UI.fields(new String[]{"Seller ID","Name","Password (blank keeps existing)","Gender"},id,name,pass,gender),buttons,t);
    }
    private JPanel layout(JPanel fields,JPanel buttons,JTable table){JPanel p=new JPanel(new BorderLayout(12,12));p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));JPanel top=new JPanel(new BorderLayout());top.add(fields);top.add(buttons,BorderLayout.SOUTH);p.add(top,BorderLayout.NORTH);p.add(new JScrollPane(table));return p;}
}
