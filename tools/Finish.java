import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/**
 * Finish lsd.jar CLASSDIR [firmware class that may be replaced]...
 * Makes compiled classes fit for the unit's J9 VM (class version 46, no frames) and refuses what would fail there:
 * a java.* method the firmware itself never calls, a string '+', a class literal, or a firmware class replaced by accident.
 */
public class Finish implements Opcodes {
    /** Not called by firmware code, but seen to work on a K3663 unit. */
    static final Set<String> SEEN=Set.of();

    static void refs(ClassNode c,Set<String> out) {
        for(MethodNode m:c.methods) for(AbstractInsnNode i:m.instructions.toArray())
            if(i instanceof MethodInsnNode x && x.owner.startsWith("java/")) out.add(x.owner+"."+x.name+x.desc);
            else if(i instanceof InvokeDynamicInsnNode || i instanceof LdcInsnNode l && l.cst instanceof Type) out.add("not for J9: "+c.name+"."+m.name);
    }
    static ClassNode read(byte[] b) { ClassNode c=new ClassNode(); new ClassReader(b).accept(c,ClassReader.SKIP_FRAMES|ClassReader.SKIP_DEBUG); return c; }

    public static void main(String[] a) throws Exception {
        Set<String> may=new TreeSet<>(Arrays.asList(a).subList(2,a.length)), used=new TreeSet<>(), replaced=new TreeSet<>();
        List<Path> ours;
        try(var s=Files.walk(Path.of(a[1]))) { ours=s.filter(p->p.toString().endsWith(".class")).toList(); }
        try(JarFile fw=new JarFile(a[0])) {
            for(Path p:ours) {
                ClassNode c=read(Files.readAllBytes(p));
                if(fw.getEntry(c.name+".class")!=null) replaced.add(c.name);
                refs(c,used);
                c.version=V1_2;
                ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
                c.accept(w);
                Files.write(p,w.toByteArray());
            }
            if(!replaced.equals(may)) throw new Error("firmware classes replaced: "+replaced+", expected: "+may);
            used.removeAll(SEEN);
            for(var e:Collections.list(fw.entries())) if(e.getName().endsWith(".class") && !used.isEmpty()) {
                Set<String> s=new HashSet<>();
                refs(read(fw.getInputStream(e).readAllBytes()),s);
                used.removeAll(s);
            }
        }
        if(!used.isEmpty()) throw new Error("not known to exist on the unit: "+used);
        System.out.println("PASS "+ours.size()+" classes fit for the unit, replaced firmware classes: "+replaced);
    }
}
