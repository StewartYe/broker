package vip.bitcove.nexus.dao;

import javassist.*;
import javassist.bytecode.AnnotationsAttribute;
import javassist.bytecode.ConstPool;
import javassist.bytecode.annotation.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Results;
import vip.bitcove.nexus.dao.repository.ClearingResultRepository;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Stream;

@Slf4j
public class PersistenceCompatibleHandler {

    public static final Annotation[] ANNOTATIONS = new Annotation[0];

    public static void annotateMappers(String... repos) throws Exception {
        ClassClassPath cp = new ClassClassPath(PersistenceCompatibleHandler.class);
        ClassPool.getDefault().insertClassPath(cp);
        CtClass[] classes = ClassPool.getDefault().get(repos);
        for (var clazz : classes) {
            annotateMapper(clazz);
        }
        Stream.of(ClearingResultRepository.class.getDeclaredMethods())
                .forEach(m -> {
                    log.info("{} is annotated with {}", m, m.getDeclaredAnnotations());
                });
    }

    public static void annotateMapper(CtClass mapper) throws NotFoundException, IOException, CannotCompileException, ClassNotFoundException {
        ConstPool cst = mapper.getClassFile().getConstPool();
        for (var m : mapper.getDeclaredMethods()) {
            if (m.getAnnotation(ResultType.class) != null) {
                var rt = (ResultType) m.getAnnotation(ResultType.class);
                Annotation[] as = genAnnotation(rt, cst);
                if (as.length != 0) {
                    CtMethod ctm = mapper.getDeclaredMethod(m.getName(), m.getParameterTypes());
                    AnnotationsAttribute attr = (AnnotationsAttribute) ctm.getMethodInfo2().getAttribute(AnnotationsAttribute.visibleTag);
                    attr.removeAnnotation(ResultType.class.getName());
                    for (Annotation a : as) {
                        attr.addAnnotation(a);
                    }
                    ctm.getMethodInfo2().addAttribute(attr);
                }
            }
        }
        mapper.writeFile();
        mapper.toClass();
    }

    private static Annotation[] genAnnotation(ResultType rt, ConstPool cst) throws ClassNotFoundException {
        if (rt.value().isAnnotationPresent(Entity.class)) {
            var col = Arrays.stream(rt.value().getDeclaredFields())
                    .filter(f -> f.isAnnotationPresent(Column.class))
                    .map(f -> {
                        Annotation a = new Annotation(Result.class.getName(), cst);
                        a.addMemberValue("id", new BooleanMemberValue(f.isAnnotationPresent(Id.class), cst));
                        a.addMemberValue("column", new StringMemberValue(f.getAnnotation(Column.class).name(), cst));
                        a.addMemberValue("property", new StringMemberValue(f.getName(), cst));
                        a.addMemberValue("javaType", new ClassMemberValue(f.getType().getName(), cst));
                        return new AnnotationMemberValue(a, cst);
                    })
                    .toArray();
            Annotation results = new Annotation(Results.class.getName(), cst);
            ArrayMemberValue av = new ArrayMemberValue(cst);
            MemberValue[] members = new MemberValue[col.length];
            for (int i = 0; i < col.length; i++) {
                members[i] = (MemberValue) col[i];
            }
            av.setValue(members);
            results.addMemberValue("value", av);
            return new Annotation[]{results};
        }
        return ANNOTATIONS;
    }
}
