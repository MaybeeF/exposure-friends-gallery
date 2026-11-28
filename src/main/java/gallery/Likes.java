package gallery;
import java.util.*; import java.nio.file.*; import java.io.*;
public final class Likes {
 private final Path file; private final Properties data=new Properties();
 public Likes(Path file) throws IOException {this.file=file;if(Files.exists(file))try(var in=Files.newInputStream(file)){data.load(in);}}
 private Set<String> voters(String id){Set<String> s=new HashSet<>();String raw=data.getProperty(id,"");if(!raw.isEmpty())s.addAll(Arrays.asList(raw.split(",")));return s;}
 public Set<String> voterIds(String id){return Set.copyOf(voters(id));}
 public int count(String id){return voters(id).size();}
 public boolean has(String id,UUID user){return voters(id).contains(user.toString());}
 public void toggle(String id,UUID user)throws IOException{Set<String>s=voters(id);if(!s.add(user.toString()))s.remove(user.toString());if(s.isEmpty())data.remove(id);else data.setProperty(id,String.join(",",s));Path tmp=Files.createTempFile(file.toAbsolutePath().getParent(),"friendsgallery-",".tmp");try{try(var out=Files.newOutputStream(tmp)){data.store(out,"Exposure Friends Gallery");}try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);}}
}
