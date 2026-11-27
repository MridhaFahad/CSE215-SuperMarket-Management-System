package supermarket;
import java.nio.file.*;
import java.math.BigDecimal;
import java.util.*;
public final class StoreTest {
    interface Checked { void run() throws Exception; }
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void rejects(Checked c) throws Exception {try{c.run();throw new AssertionError("Expected rejection");}catch(IllegalArgumentException|ArithmeticException expected){}}
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("supermarket-test");
        try {
            Store s=new Store(dir);char[] pass="test-password".toCharArray();check(s.needsAdmin());s.setupAdmin(pass);check(s.authenticate("admin",pass,true));check(!s.authenticate("admin",pass,false));check(!s.authenticate("admin","wrong".toCharArray(),true));
            s.putSeller("s1","Seller",pass,"Other",false);check(s.authenticate("s1",pass,false));check(!s.authenticate("s1",pass,true));rejects(()->s.putSeller("s1","Seller",pass,"Other",false));s.putSeller("s1","Updated",new char[0],"Other",true);check(s.authenticate("s1",pass,false));check(!Files.readAllLines(dir.resolve("accounts.txt")).toString().contains("test-password"));
            s.putProduct("p1","Rice","10","12.50","Food",false);rejects(()->s.putProduct("p1","Rice","10","12.50","Food",false));rejects(()->s.putProduct("p2","Rice","-1","12.50","Food",false));rejects(()->s.putProduct("p2","Rice","1","0","Food",false));rejects(()->s.putProduct("p2","Rice","1","1.234","Food",false));rejects(()->s.putProduct("p2","Bad/name","1","1","Food",false));
            s.putProduct("p1","Rice","8","12.50","Food",true);Map<String,Integer> cart=new LinkedHashMap<>();Map<String,BigDecimal> prices=new HashMap<>();cart.put("p1",9);prices.put("p1",new BigDecimal("12.50"));rejects(()->s.checkout(cart,prices));check(s.products().get(0).getQty().equals("8"));cart.put("p1",3);prices.put("p1",new BigDecimal("1.00"));rejects(()->s.checkout(cart,prices));prices.put("p1",new BigDecimal("12.50"));check(s.checkout(cart,prices).equals(new BigDecimal("37.50")));Store reloaded=new Store(dir);check(reloaded.products().get(0).getQty().equals("5"));check(reloaded.authenticate("s1",pass,false));reloaded.deleteProduct("p1");reloaded.deleteSeller("s1");check(new Store(dir).products().isEmpty());check(!new Store(dir).authenticate("s1",pass,false));System.out.println("PASS: authentication, roles, password hashing, CRUD, validation, checkout, persistence");
        } finally {try(java.util.stream.Stream<Path> paths=Files.walk(dir)){for(Path p:(Iterable<Path>)paths.sorted(Comparator.reverseOrder())::iterator)Files.deleteIfExists(p);}}
    }
}
