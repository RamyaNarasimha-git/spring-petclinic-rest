package org.springframework.samples.petclinic.util;

/**
 * Sample greeter utility used to demonstrate branch/commit/PR automation.
 */
public final class SampleGreeter {

    private SampleGreeter() {
        // Utility class
    }

    public static String greet(String name) {
        if (name == null || name.isBlank()) {
            return "Hello";
        }
        return "Hello, " + name;
    }
}
