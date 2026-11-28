package gallery;
import java.nio.file.*;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
public final class ExportNames {
 private ExportNames(){}
 public static String base(long seconds,String title,String creator){
  String date=seconds>0?DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss").withZone(ZoneId.systemDefault()).format(Instant.ofEpochSecond(seconds)):"unknown-date";
  String label=title==null||title.isBlank()?creator:title;
  label=(label==null?"":label).replaceAll("[\\p{Cntrl}<>:\"/\\\\|?*]","_").strip();
  if(label.length()>80)label=label.substring(0,label.offsetByCodePoints(0,Math.min(60,label.codePointCount(0,label.length()))));
  label=label.replaceAll("[. ]+$","");
  return "Exposure_"+date+(label.isEmpty()?"":"_"+label);
 }
 public static Path reserve(Path dir,String base)throws IOException{
  Files.createDirectories(dir);
  for(int i=0;i<10000;i++){Path p=dir.resolve(base+(i==0?"":"_"+(i+1))+".png");try{return Files.createFile(p);}catch(FileAlreadyExistsException ignored){}}
  throw new IOException("Too many files with the same name");
 }
}
