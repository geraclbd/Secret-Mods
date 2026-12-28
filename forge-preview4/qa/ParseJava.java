import java.nio.file.*;
import java.util.*;
import javax.tools.*;
import com.sun.source.util.JavacTask;
public class ParseJava {
 public static void main(String[] args) throws Exception {
  JavaCompiler compiler=ToolProvider.getSystemJavaCompiler();
  try(StandardJavaFileManager fm=compiler.getStandardFileManager(null,Locale.ROOT,null)){
   List<java.io.File> files=new ArrayList<>();
   try(java.util.stream.Stream<Path> paths=Files.walk(Paths.get(args[0]))) {paths.filter(p->p.toString().endsWith(".java")).forEach(p->files.add(p.toFile()));}
   DiagnosticCollector<JavaFileObject> dc=new DiagnosticCollector<>();
   JavacTask task=(JavacTask)compiler.getTask(null,fm,dc,Arrays.asList("-proc:none","-source","8","-encoding","UTF-8"),null,fm.getJavaFileObjectsFromFiles(files));
   int n=0; for(Object o:task.parse()) n++;
   long errors=dc.getDiagnostics().stream().filter(d->d.getKind()==Diagnostic.Kind.ERROR).peek(System.err::println).count();
   System.out.println("Parsed "+n+" Java units; syntax errors="+errors+" (not type-checking)");
   if(errors!=0)System.exit(1);
  }
 }
}
