package org.example.fixtures;

import java.util.List;

public final class TestFixtures {

    public static class Root {}

    public static class Child extends Root {}

    public static class Grandchild extends Child {}

    public static class Empty {}

    public interface Marker {}

    public abstract static class AbstractBase {}

    public record Point(int x, int y) {}

    public enum Status { ACTIVE, DONE }

    public static class FieldsBase {
        private int first;
        protected static int second;
    }

    public static class FieldsChild extends FieldsBase {
        private String third;
    }

    public interface FieldContract { int LIMIT = 42; }

    public static class Assignments {
        public static int calculate() {
            int x = 1;
            int y = 2;
            x++;
            return x + y;
        }
    }

    public static class Loop {
        public static int sum(int limit) {
            int sum = 0;
            for (int i = 0; i < limit; i++) sum += i;
            return sum;
        }
    }

    public static class Calls {
        public static int calculate(List<String> values, String text) {
            return Math.abs(text.length()) + values.size();
        }
    }

    public static class DenseSwitch {
        public static int choose(int value) {
            switch (value) {
                case 1: return 10;
                case 2: return 20;
                case 3: return 30;
                default: return 0;
            }
        }
    }

    public static class SparseSwitch {
        public static int choose(int value) {
            switch (value) {
                case 1: return 10;
                case 100: return 20;
                case 10000: return 30;
                default: return 0;
            }
        }
    }

    public static class LambdaExample {
        public static Runnable create() {
            return () -> System.out.println("Lambda");
        }
    }

    public static class Initializers {
        static {
            System.out.println("Static initializer");
        }
    }

    public interface DefaultCalls {
        default void ping() {
            System.out.println("Default method");
        }
    }

    public static class NativeExample {
        public native void run();
    }

    public static class MethodParent {
        public void run() {}
        private void secret() {}
        public static void utility() {}
    }

    public static class MethodChild extends MethodParent {
        @Override public void run() {}
        public void run(int value) {}
        public void secret() {}
        public static void utility() {}
    }

    public static class MethodInherited extends MethodParent {}

    public interface Task { void execute(); }

    public interface TaskAlias extends Task {}

    public interface AnotherTask { void execute(); }

    public static class TaskImpl implements TaskAlias, AnotherTask {
        @Override public void execute() {}
    }

    public interface Processor<T> { void process(T value); }

    public static class StringProcessor implements Processor<String> {
        @Override public void process(String value) {}
    }

    public static class NumberParent {
        public Number value() { return null; }
    }

    public static class IntegerChild extends NumberParent {
        @Override public Integer value() { return null; }
    }

    public static class PackageParent { void work() {} }

    public static class PackageChild extends PackageParent {
        @Override void work() {}
    }
}
