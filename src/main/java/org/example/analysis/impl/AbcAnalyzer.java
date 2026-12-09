package org.example.analysis.impl;

import org.example.analysis.Analyzer;
import org.example.model.AbcMetrics;
import org.example.model.AbcVector;

import java.lang.classfile.ClassModel;
import java.lang.classfile.Opcode;
import java.lang.classfile.instruction.*;
import java.util.HashMap;
import java.util.Map;

public class AbcAnalyzer implements Analyzer<AbcMetrics> {

    @Override
    public AbcMetrics analyze(Map<String, ClassModel> classes) {
        Map<String, AbcVector> classMetrics = new HashMap<>();

        long totalA = 0;
        long totalB = 0;
        long totalC = 0;

        for (ClassModel model : classes.values()) {
            long a = 0;
            long b = 0;
            long c = 0;

            for (var method : model.methods()) {
                var code = method.code();

                if (code.isEmpty()) {
                    continue;
                }

                for (var element : code.get()) {
                    if (element instanceof StoreInstruction) {
                        a++;
                    } else if (element instanceof InvokeInstruction || element instanceof InvokeDynamicInstruction) {
                        b++;
                    } else if (element instanceof BranchInstruction branch && isConditional(branch.opcode())) {
                        c++;
                    } else if (element instanceof TableSwitchInstruction || element instanceof LookupSwitchInstruction) {
                        c++;
                    }
                }
            }

            String name = model.thisClass().asInternalName();
            classMetrics.put(name, new AbcVector(a, b, c));

            totalA += a;
            totalB += b;
            totalC += c;
        }

        return new AbcMetrics(classMetrics, new AbcVector(totalA, totalB, totalC));
    }

    private boolean isConditional(Opcode opcode) {
        return switch (opcode) {
            case IFEQ, IFNE, IFLT, IFGE, IFGT, IFLE,
                 IF_ICMPEQ, IF_ICMPNE, IF_ICMPLT,
                 IF_ICMPGE, IF_ICMPGT, IF_ICMPLE,
                 IF_ACMPEQ, IF_ACMPNE,
                 IFNULL, IFNONNULL -> true;
            default -> false;
        };
    }
}
