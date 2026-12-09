package org.example.analysis;

import java.lang.classfile.ClassModel;
import java.util.Map;

public interface Analyzer<R> {

    R analyze(Map<String, ClassModel> classes);
}
