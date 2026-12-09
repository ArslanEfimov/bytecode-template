package org.example.analysis.impl;

import org.example.analysis.Analyzer;
import org.example.model.MethodOverrideMetrics;

import java.lang.classfile.ClassModel;
import java.lang.classfile.MethodModel;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.reflect.AccessFlag;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MethodOverrideAnalyzer implements Analyzer<MethodOverrideMetrics> {

    @Override
    public MethodOverrideMetrics analyze(Map<String, ClassModel> classes) {
        Map<String, Integer> counts = new HashMap<>();
        long total = 0;

        for (ClassModel model : classes.values()) {
            if (model.flags().has(AccessFlag.INTERFACE)) {
                continue;
            }

            List<ClassModel> ancestors = findAncestors(model, classes);
            int count = 0;

            for (MethodModel method : model.methods()) {
                if (isCandidate(method) && overridesAny(model, method, ancestors)) {
                    count++;
                }
            }

            String name = model.thisClass().asInternalName();
            counts.put(name, count);
            total += count;
        }

        double average = counts.isEmpty() ? 0.0 : (double) total / counts.size();

        return new MethodOverrideMetrics(counts, average);
    }

    private boolean overridesAny(ClassModel owner, MethodModel method, List<ClassModel> ancestors) {
        for (ClassModel ancestor : ancestors) {
            for (MethodModel inherited : ancestor.methods()) {
                if (!isCandidate(inherited) || inherited.flags().has(AccessFlag.FINAL)
                        || !isAccessible(inherited, ancestor, owner)) {
                    continue;
                }

                if (matchesDirectlyOrThroughBridge(owner, method, inherited)) {
                    return true;
                }
            }
        }

        return false;
    }

    private List<ClassModel> findAncestors(ClassModel model, Map<String, ClassModel> classes) {
        List<ClassModel> ancestors = new ArrayList<>();
        Deque<String> pending = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        visited.add(model.thisClass().asInternalName());
        addParents(model, pending);

        while (!pending.isEmpty()) {
            String name = pending.removeFirst();

            if (!visited.add(name)) {
                continue;
            }

            ClassModel ancestor = classes.get(name);

            if (ancestor == null) {
                continue;
            }

            ancestors.add(ancestor);
            addParents(ancestor, pending);
        }

        return ancestors;
    }

    private void addParents(ClassModel model, Deque<String> pending) {
        model.superclass().ifPresent(parent ->
                pending.addLast(parent.asInternalName())
        );

        for (var parent : model.interfaces()) {
            pending.addLast(parent.asInternalName());
        }
    }

    private boolean sameSignature(MethodModel first, MethodModel second) {
        String firstName = first.methodName().stringValue();
        String secondName = second.methodName().stringValue();

        return firstName.equals(secondName) && first.methodTypeSymbol().parameterList().equals(second.methodTypeSymbol().parameterList());
    }

    private boolean matchesDirectlyOrThroughBridge(ClassModel owner, MethodModel method, MethodModel inherited) {
        if (sameSignature(method, inherited)) {
            return true;
        }

        for (MethodModel bridge : owner.methods()) {
            if (bridge.flags().has(AccessFlag.BRIDGE) && sameSignature(bridge, inherited) && delegatesTo(bridge, owner, method)) {
                return true;
            }
        }

        return false;
    }

    private boolean delegatesTo(MethodModel bridge, ClassModel owner, MethodModel method) {
        var code = bridge.code();

        if (code.isEmpty()) {
            return false;
        }

        String ownerName = owner.thisClass().asInternalName();
        String methodName = method.methodName().stringValue();

        for (var element : code.get()) {
            if (element instanceof InvokeInstruction call
                    && call.owner().asInternalName().equals(ownerName)
                    && call.name().stringValue().equals(methodName)
                    && call.typeSymbol().equals(method.methodTypeSymbol())) {
                return true;
            }
        }

        return false;
    }

    private boolean isAccessible(MethodModel method, ClassModel declaringClass, ClassModel subclass) {
        var flags = method.flags();

        if (flags.has(AccessFlag.PUBLIC) || flags.has(AccessFlag.PROTECTED)) {
            return true;
        }

        String declaringPackage = declaringClass.thisClass()
                .asSymbol().packageName();

        String subclassPackage = subclass.thisClass()
                .asSymbol().packageName();

        return declaringPackage.equals(subclassPackage);
    }

    private boolean isCandidate(MethodModel method) {
        String name = method.methodName().stringValue();

        if (name.equals("<init>") || name.equals("<clinit>")) {
            return false;
        }

        var flags = method.flags();

        return !flags.has(AccessFlag.STATIC)
                && !flags.has(AccessFlag.PRIVATE)
                && !flags.has(AccessFlag.SYNTHETIC)
                && !flags.has(AccessFlag.BRIDGE);
    }
}