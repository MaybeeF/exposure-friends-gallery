package gallery;
import java.nio.file.*;import java.io.*;import java.util.*;
public final class PhotoStore {
 private final Path file; private final Properties p=new Properties();
 public PhotoStore(Path file)throws IOException{this.file=file;if(Files.exists(file))try(var in=Files.newInputStream(file)){p.load(in);}}
 private String key(String id,String field){return Base64.getUrlEncoder().withoutPadding().encodeToString(id.getBytes(java.nio.charset.StandardCharsets.UTF_8))+"."+field;}
 public String get(String id,String field){return p.getProperty(key(id,field),"");}
 public void put(String id,String field,String value){if(value.isEmpty())p.remove(key(id,field));else p.setProperty(key(id,field),value);}
 public boolean favorite(String id,UUID u){return get(id,"fav."+u).equals("1");}
 public void toggleFavorite(String id,UUID u){put(id,"fav."+u,favorite(id,u)?"":"1");}
 public List<String> comments(String id){String s=get(id,"comments");return s.isEmpty()?List.of():List.of(s.split("\n",-1));}
 public boolean comment(String id,String name,String text){var list=new ArrayList<>(comments(id));if(list.size()>=50)return false;list.add(name+": "+text);put(id,"comments",String.join("\n",list));return true;}
 public void save()throws IOException{Path tmp=Files.createTempFile(file.toAbsolutePath().getParent(),"fg-meta-",".tmp");try{try(var out=Files.newOutputStream(tmp)){p.store(out,"Exposure Friends Gallery metadata");}try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);}}
}
