package org.example;

import org.testng.TestNG;

import java.io.File;
import java.util.List;

public class Main {

    // main function to run the whole suite through testng.xml
    public static void main(String[] args) {
        File suite = new File("testng.xml");
        if (!suite.exists()) {
            // IntelliJ may start from the parent folder when the Maven module is nested
            suite = new File("Software_Testing/testng.xml");
        }
        if (!suite.exists()) {
            System.out.println("testng.xml not found. Run from the Software_Testing folder or run testng.xml directly.");
            return;
        }

        TestNG testng = new TestNG();
        testng.setTestSuites(List.of(suite.getPath()));
        testng.run();
    }
}