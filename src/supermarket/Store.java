package supermarket;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.util.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Single-process file-backed repository. Writes replace complete snapshots. */
public final class Store {
    private final Path productsFile, sellersFile;
    private final Map<String, ProductManager> products = new LinkedHashMap<>();
    private final Map<String, SellerManager> sellers = new LinkedHashMap<>();
    public Store(Path dir) throws IOException {
        Files.createDirectories(dir);
        productsFile = dir.resolve("products.txt"); sellersFile = dir.resolve("accounts.txt");
        if (Files.exists(productsFile)) for (String line : Files.readAllLines(productsFile, StandardCharsets.UTF_8)) {
            String[] a = line.split("/", -1); if (a.length != 5) throw new IOException("Invalid product record");
            ProductManager p = product(a[0],a[1],a[2],a[3],a[4]);
            if (products.put(p.getId(),p)!=null) throw new IOException("Duplicate product ID");
        }
        if (Files.exists(sellersFile)) for (String line : Files.readAllLines(sellersFile, StandardCharsets.UTF_8)) {
            String[] a = line.split("/", -1); if(a.length != 4) throw new IOException("Invalid account record");
            SellerManager s = seller(a[0],a[1],a[2],a[3]);
            if(sellers.put(s.getId(),s)!=null) throw new IOException("Duplicate account ID");
        }
    }
    static String field(String v) { v=v.trim(); if(v.isEmpty() || v.contains("/") || v.contains("\n") || v.contains("\r")) throw new IllegalArgumentException("Required fields must not contain / or newlines."); return v; }
    static ProductManager product(String id,String name,String qty,String price,String cat) {
        int q=Integer.parseInt(qty.trim()); BigDecimal p=new BigDecimal(price.trim()).setScale(2,java.math.RoundingMode.UNNECESSARY);
        if(q<0 || p.signum()<=0) throw new IllegalArgumentException("Quantity must be nonnegative and price positive.");
        return new ProductManager(field(id),field(name),Integer.toString(q),p.toPlainString(),field(cat));
    }
    static SellerManager seller(String id,String name,String hash,String gender) { SellerManager s=new SellerManager(); s.setId(field(id)); s.setName(field(name)); s.setSPassword(hash); s.setSGender(field(gender)); return s; }
    private static void write(Path file,List<String> lines) throws IOException {
        Path temp=Files.createTempFile(file.getParent(),"save-",".tmp");
        try { Files.write(temp,lines,StandardCharsets.UTF_8); try { Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); } catch(AtomicMoveNotSupportedException e) { Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING); } } finally { Files.deleteIfExists(temp); }
    }
    private void saveProducts(Map<String,ProductManager> next) throws IOException { List<String> lines=new ArrayList<>(); for(ProductManager p:next.values()) lines.add(String.join("/",p.getId(),p.getName(),p.getQty(),p.getPrice(),p.getCat())); write(productsFile,lines); products.clear(); products.putAll(next); }
    private void saveSellers(Map<String,SellerManager> next) throws IOException { List<String> lines=new ArrayList<>(); for(SellerManager s:next.values()) lines.add(String.join("/",s.getId(),s.getName(),s.getSPassword(),s.getSGender())); write(sellersFile,lines); sellers.clear(); sellers.putAll(next); }
    public List<ProductManager> products() { List<ProductManager> copy=new ArrayList<>(); for(ProductManager p:products.values()) copy.add(product(p.getId(),p.getName(),p.getQty(),p.getPrice(),p.getCat())); return copy; }
    public List<SellerManager> sellers() { List<SellerManager> copy=new ArrayList<>(); for(SellerManager s:sellers.values()) if(!s.getId().equals("admin")) copy.add(seller(s.getId(),s.getName(),"",s.getSGender())); return copy; }
    public void putProduct(String id,String name,String qty,String price,String cat,boolean update) throws IOException { ProductManager p=product(id,name,qty,price,cat); if(products.containsKey(p.getId())!=update) throw new IllegalArgumentException(update?"Product not found.":"Duplicate product ID."); Map<String,ProductManager> next=new LinkedHashMap<>(products); next.put(p.getId(),p); saveProducts(next); }
    public void deleteProduct(String id) throws IOException { Map<String,ProductManager> next=new LinkedHashMap<>(products); if(next.remove(id)==null) throw new IllegalArgumentException("Product not found."); saveProducts(next); }
    public boolean needsAdmin() { return !sellers.containsKey("admin"); }
    public void setupAdmin(char[] password) throws IOException { if(!needsAdmin()) throw new IllegalStateException("Admin already configured."); saveAccount("admin","Administrator",password,"Not specified",false); }
    public void putSeller(String id,String name,char[] password,String gender,boolean update) throws IOException { if(field(id).equals("admin")) throw new IllegalArgumentException("Reserved ID."); saveAccount(id,name,password,gender,update); }
    private void saveAccount(String id,String name,char[] password,String gender,boolean update) throws IOException { id=field(id); if(sellers.containsKey(id)!=update) throw new IllegalArgumentException(update?"Seller not found.":"Duplicate seller ID."); String hash=update && password.length==0?sellers.get(id).getSPassword():hash(password); SellerManager s=seller(id,name,hash,gender); Map<String,SellerManager> next=new LinkedHashMap<>(sellers); next.put(id,s); saveSellers(next); }
    public void deleteSeller(String id) throws IOException { if(id.equals("admin")) throw new IllegalArgumentException("Reserved ID."); Map<String,SellerManager> next=new LinkedHashMap<>(sellers); if(next.remove(id)==null) throw new IllegalArgumentException("Seller not found."); saveSellers(next); }
    private static byte[] derive(char[] password,byte[] salt) { PBEKeySpec spec=new PBEKeySpec(password,salt,210000,256); try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); } catch(GeneralSecurityException e) { throw new IllegalStateException(e); } finally { spec.clearPassword(); } }
    private static String hash(char[] password) { if(password.length<8) throw new IllegalArgumentException("Password must contain at least 8 characters."); byte[] salt=new byte[16]; new SecureRandom().nextBytes(salt); return Base64.getUrlEncoder().encodeToString(salt)+":"+Base64.getUrlEncoder().encodeToString(derive(password,salt)); }
    public boolean authenticate(String id,char[] password,boolean admin) { id=id.trim(); SellerManager s=sellers.get(id); if(s==null || admin!=id.equals("admin")) return false; String[] a=s.getSPassword().split(":"); return MessageDigest.isEqual(Base64.getUrlDecoder().decode(a[1]),derive(password,Base64.getUrlDecoder().decode(a[0]))); }
    public BigDecimal checkout(Map<String,Integer> cart,Map<String,BigDecimal> expectedPrices) throws IOException { if(cart.isEmpty()) throw new IllegalArgumentException("Bill is empty."); Map<String,ProductManager> next=new LinkedHashMap<>(products); BigDecimal total=BigDecimal.ZERO; for(Map.Entry<String,Integer> e:cart.entrySet()) { ProductManager p=next.get(e.getKey()); int q=e.getValue(); if(p==null || q<=0 || q>Integer.parseInt(p.getQty())) throw new IllegalArgumentException("Insufficient stock for "+e.getKey()); BigDecimal price=new BigDecimal(p.getPrice()); if(!price.equals(expectedPrices.get(e.getKey()))) throw new IllegalArgumentException("Price changed. Clear and rebuild bill."); total=total.add(price.multiply(BigDecimal.valueOf(q))); next.put(p.getId(),product(p.getId(),p.getName(),Integer.toString(Integer.parseInt(p.getQty())-q),p.getPrice(),p.getCat())); } saveProducts(next); return total; }
}
