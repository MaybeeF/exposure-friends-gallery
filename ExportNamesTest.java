import gallery.ExportNames;
import java.nio.file.*;
public class ExportNamesTest {
 public static void main(String[] args)throws Exception{
  Path dir=Files.createTempDirectory("fg-test");
  String base=ExportNames.base(1795900000L,"村/夜:景?", "Player");
  if(!base.endsWith("村_夜_景_"))throw new AssertionError(base);
  Path a=ExportNames.reserve(dir,base);Files.writeString(a,"original");Path b=ExportNames.reserve(dir,base);
  if(a.equals(b)||!Files.readString(a).equals("original")||!b.getFileName().toString().endsWith("_2.png"))throw new AssertionError();
  if(!ExportNames.base(0,"","Player").equals("Exposure_unknown-date_Player"))throw new AssertionError();
  Files.delete(a);Files.delete(b);Files.delete(dir);System.out.println("ExportNames tests passed");
 }
}
