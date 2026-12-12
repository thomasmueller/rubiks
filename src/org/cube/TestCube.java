package org.cube;

import java.util.ArrayList;
import java.util.List;

/**
 * Test suite for the Rubik's cube logic.
 * Ported from docs/js/test-cube.js.
 */
public class TestCube {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("🧪 Running Rubik's Cube Tests\n");
        List<Test> tests = new ArrayList<>();

        // Test initial state
        tests.add(new Test("Initial cube should be solved", () -> {
            Cube cube = new Cube();
            assertTrue(cube.isSolved(), "Initial cube should be in solved state");
            assertValidCube(cube, "Initial cube should have valid corner pieces");
        }));

        // Test single rotations maintain cube validity
        tests.add(new Test("Single column down rotation should maintain cube validity", () -> {
            Cube cube = new Cube();
            cube.rotateColumnDown(0);
            assertValidCube(cube, "Cube should remain valid after column down rotation");
            assertTrue(!cube.isSolved(), "Cube should not be solved after rotation");
        }));

        tests.add(new Test("Single column up rotation should maintain cube validity", () -> {
            Cube cube = new Cube();
            cube.rotateColumnUp(1);
            assertValidCube(cube, "Cube should remain valid after column up rotation");
        }));

        tests.add(new Test("Single row left rotation should maintain cube validity", () -> {
            Cube cube = new Cube();
            cube.rotateRowLeft(0);
            assertValidCube(cube, "Cube should remain valid after row left rotation");
        }));

        tests.add(new Test("Single row right rotation should maintain cube validity", () -> {
            Cube cube = new Cube();
            cube.rotateRowRight(2);
            assertValidCube(cube, "Cube should remain valid after row right rotation");
        }));

        tests.add(new Test("Front face clockwise rotation should maintain cube validity", () -> {
            Cube cube = new Cube();
            cube.rotateFrontClockwise();
            assertValidCube(cube, "Cube should remain valid after front clockwise rotation");
        }));

        tests.add(new Test("Front face counter-clockwise rotation should maintain cube validity", () -> {
            Cube cube = new Cube();
            cube.rotateFrontCounterClockwise();
            assertValidCube(cube, "Cube should remain valid after front counter-clockwise rotation");
        }));

        // Test the problematic sequence: "rotate clockwise" + "move all columns up"
        tests.add(new Test("Problematic sequence: Front clockwise + All columns up should maintain validity", () -> {
            Cube cube = new Cube();
            for (int i = 0; i < 5; i++) {
                cube.rotateFrontClockwise();
                assertValidCube(cube, "Cube should remain valid after front clockwise rotation (iteration " + (i + 1) + ")");
                cube.rotateAllColumnsUp();
                assertValidCube(cube, "Cube should remain valid after all columns up rotation (iteration " + (i + 1) + ")");
            }
        }));

        // Test reverse operations should return to original state
        tests.add(new Test("Column down followed by column up should return to original state", () -> {
            Cube cube = new Cube();
            String[][][] initialState = cube.getState();

            cube.rotateColumnDown(1);
            assertValidCube(cube, "Cube should remain valid after column down");
            cube.rotateColumnUp(1);
            assertValidCube(cube, "Cube should remain valid after column up");
            assertEqual(cube.getState(), initialState, "Cube should return to original state");
        }));

        tests.add(new Test("Row left followed by row right should return to original state", () -> {
            Cube cube = new Cube();
            String[][][] initialState = cube.getState();

            cube.rotateRowLeft(0);
            assertValidCube(cube, "Cube should remain valid after row left");
            cube.rotateRowRight(0);
            assertValidCube(cube, "Cube should remain valid after row right");
            assertEqual(cube.getState(), initialState, "Cube should return to original state");
        }));

        tests.add(new Test("Front clockwise followed by counter-clockwise should return to original state", () -> {
            Cube cube = new Cube();
            String[][][] initialState = cube.getState();

            cube.rotateFrontClockwise();
            assertValidCube(cube, "Cube should remain valid after front clockwise");
            cube.rotateFrontCounterClockwise();
            assertValidCube(cube, "Cube should remain valid after front counter-clockwise");
            assertEqual(cube.getState(), initialState, "Cube should return to original state");
        }));

        // Test 4x rotations should return to original state
        tests.add(new Test("4x column down rotations should return to original state", () -> {
            Cube cube = new Cube();
            String[][][] initialState = cube.getState();

            for (int i = 0; i < 4; i++) {
                cube.rotateColumnDown(0);
                assertValidCube(cube, "Cube should remain valid after column down rotation " + (i + 1));
            }
            assertEqual(cube.getState(), initialState, "Cube should return to original state after 4 rotations");
        }));

        tests.add(new Test("4x front clockwise rotations should return to original state", () -> {
            Cube cube = new Cube();
            String[][][] initialState = cube.getState();

            for (int i = 0; i < 4; i++) {
                cube.rotateFrontClockwise();
                assertValidCube(cube, "Cube should remain valid after front clockwise rotation " + (i + 1));
            }
            assertEqual(cube.getState(), initialState, "Cube should return to original state after 4 rotations");
        }));

        // Test all columns up vs individual columns
        tests.add(new Test("All columns up should equal three individual column ups", () -> {
            Cube cube1 = new Cube();
            Cube cube2 = new Cube();

            // Method 1: Use rotateAllColumnsUp
            cube1.rotateAllColumnsUp();
            assertValidCube(cube1, "Cube1 should remain valid after all columns up");

            // Method 2: Use individual rotateColumnUp for each column
            cube2.rotateColumnUp(0);
            cube2.rotateColumnUp(1);
            cube2.rotateColumnUp(2);
            assertValidCube(cube2, "Cube2 should remain valid after individual column ups");

            assertEqual(cube1.getState(), cube2.getState(), "Both methods should produce the same result");
        }));

        // Test extensive sequence that might expose corner duplication bug
        tests.add(new Test("Extensive alternating sequence should maintain cube validity", () -> {
            Cube cube = new Cube();

            for (int i = 0; i < 10; i++) {
                cube.rotateFrontClockwise();
                assertValidCube(cube, "Cube should remain valid after front clockwise (iteration " + (i + 1) + ")");
                cube.rotateAllColumnsUp();
                assertValidCube(cube, "Cube should remain valid after all columns up (iteration " + (i + 1) + ")");
                cube.rotateFrontCounterClockwise();
                assertValidCube(cube, "Cube should remain valid after front counter-clockwise (iteration " + (i + 1) + ")");
                cube.rotateAllColumnsDown();
                assertValidCube(cube, "Cube should remain valid after all columns down (iteration " + (i + 1) + ")");
            }
        }));

        // Test shuffle function
        tests.add(new Test("Shuffle should maintain cube validity", () -> {
            Cube cube = new Cube();
            cube.shuffle();
            assertValidCube(cube, "Cube should remain valid after shuffle");
            assertTrue(!cube.isSolved(), "Cube should not be solved after shuffle (extremely unlikely)");
        }));

        // Test face rotation helpers
        tests.add(new Test("Face rotation helpers should work correctly", () -> {
            Cube cube = new Cube();
            String[][] initialFrontFace = copyFace(cube.faces[Cube.FRONT]);

            // Rotate clockwise then counter-clockwise
            cube.rotateFaceClockwise(Cube.FRONT);
            cube.rotateFaceCounterClockwise(Cube.FRONT);

            assertEqual(cube.faces[Cube.FRONT], initialFrontFace, "Face should return to original state after clockwise+counter-clockwise");
        }));

        // Test specific corner validation (only visible corner)
        tests.add(new Test("Corner validation should detect invalid states", () -> {
            Cube cube = new Cube();

            // Manually create an invalid state in the VISIBLE corner (duplicate colors)
            cube.faces[Cube.FRONT][0][2] = "#ff0000"; // front-top-right (visible)
            cube.faces[Cube.TOP][2][2] = "#ff0000";    // same corner on top face (visible)
            cube.faces[Cube.RIGHT][0][0] = "#0000ff";  // same corner on right face (visible)

            Cube.Validation validation = cube.validateCube();
            assertTrue(!validation.valid, "Validation should detect invalid visible corner");
            assertTrue(validation.error != null && validation.error.contains("duplicate colors"), "Error should mention duplicate colors");
        }));

        // Test edge case: all three colors of the visible corner being the same
        tests.add(new Test("Corner validation should detect all-same-color corner", () -> {
            Cube cube = new Cube();

            // Make all three colors of the VISIBLE corner the same
            cube.faces[Cube.FRONT][0][2] = "#ff0000"; // front-top-right (visible)
            cube.faces[Cube.TOP][2][2] = "#ff0000";    // same corner on top face (visible)
            cube.faces[Cube.RIGHT][0][0] = "#ff0000";  // same corner on right face (visible)

            Cube.Validation validation = cube.validateCube();
            assertTrue(!validation.valid, "Validation should detect all-same-color visible corner");
        }));

        // Run all tests
        for (Test test : tests) {
            try {
                test.run();
                System.out.println("✅ " + test.name);
                passed++;
            } catch (AssertionError | RuntimeException e) {
                System.out.println("❌ " + test.name);
                System.out.println("   Error: " + e.getMessage() + "\n");
                failed++;
            }
        }

        System.out.println("\n📊 Test Results:");
        System.out.println("✅ Passed: " + passed);
        System.out.println("❌ Failed: " + failed);
        int total = passed + failed;
        System.out.println("📈 Success Rate: " + (total == 0 ? 100 : Math.round((passed / (double) total) * 100)) + "%");

        if (failed > 0) {
            System.exit(1);
        }
        System.out.println("\n🎉 All tests completed!");
    }

    // ------------------------------------------------------------------

    private static class Test {
        final String name;
        final Runnable body;
        Test(String name, Runnable body) { this.name = name; this.body = body; }
        void run() { body.run(); }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void assertValidCube(Cube cube, String message) {
        Cube.Validation validation = cube.validateCube();
        if (!validation.valid) {
            throw new AssertionError(message + ": " + validation.error);
        }
    }

    private static void assertEqual(String[][] a, String[][] b, String message) {
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[i].length; j++) {
                if (!a[i][j].equals(b[i][j])) {
                    throw new AssertionError(message + ". Expected: " + java.util.Arrays.deepToString(b) + ", Got: " + java.util.Arrays.deepToString(a));
                }
            }
        }
    }

    private static void assertEqual(String[][][] a, String[][][] b, String message) {
        if (!Cube.stateEquals(a, b)) {
            throw new AssertionError(message + ". Expected: " + java.util.Arrays.deepToString(b) + ", Got: " + java.util.Arrays.deepToString(a));
        }
    }

    private static String[][] copyFace(String[][] face) {
        String[][] copy = new String[3][3];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(face[i], 0, copy[i], 0, 3);
        }
        return copy;
    }
}
