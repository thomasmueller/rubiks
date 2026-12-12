package org.cube;

import java.util.Random;

/**
 * RubiksCube class - Core logic for a 3x3 Rubik's cube.
 * Ported from docs/js/rubiks-cube.js.
 */
public class Cube {
    // Faces: 0=front, 1=right, 2=top, 3=back, 4=left, 5=bottom
    public static final int FRONT = 0;
    public static final int RIGHT = 1;
    public static final int TOP = 2;
    public static final int BACK = 3;
    public static final int LEFT = 4;
    public static final int BOTTOM = 5;

    public static final String[] COLORS = {
        "#ffffff", // front (white)
        "#ff0000", // right (red)
        "#ffff00", // top (yellow)
        "#ff8000", // back (orange)
        "#0000ff", // left (blue)
        "#00ff00"  // bottom (green)
    };

    public String[][][] faces = new String[6][3][3];

    private final Random random = new Random();

    public Cube() {
        init();
    }

    /** Initialize the cube to a solved state. */
    public void init() {
        for (int s = 0; s < 6; s++) {
            for (int x = 0; x < 3; x++) {
                for (int y = 0; y < 3; y++) {
                    faces[s][x][y] = COLORS[s];
                }
            }
        }
    }

    /** Rotate a column down (implemented as 3x up). */
    public void rotateColumnDown(int col) {
        rotateColumnUp(col);
        rotateColumnUp(col);
        rotateColumnUp(col);
    }

    /** Rotate a column up (reverse of down rotation). */
    public void rotateColumnUp(int col) {
        // Store the column from each face in the vertical cycle
        String[] topCol = {faces[TOP][0][col], faces[TOP][1][col], faces[TOP][2][col]};
        String[] frontCol = {faces[FRONT][0][col], faces[FRONT][1][col], faces[FRONT][2][col]};
        String[] bottomCol = {faces[BOTTOM][2][col], faces[BOTTOM][1][col], faces[BOTTOM][0][col]};
        String[] backCol = {faces[BACK][0][col], faces[BACK][1][col], faces[BACK][2][col]}; // Back face is mirrored horizontally

        // Cycle: top -> back -> bottom -> front -> top (pieces move up)
        for (int row = 0; row < 3; row++) {
            faces[BACK][2 - row][col] = topCol[row];      // top -> back (reversed vertically and mirrored)
            faces[BOTTOM][row][col] = backCol[row];       // back -> bottom (reversed vertically)
            faces[FRONT][row][col] = bottomCol[row];      // bottom -> front
            faces[TOP][row][col] = frontCol[row];         // front -> top
        }

        // Only rotate side faces when rotating their respective columns (opposite direction)
        if (col == 0) {
            rotateFaceClockwise(LEFT); // Rotate left face clockwise when moving up
        } else if (col == 2) {
            rotateFaceClockwise(RIGHT); // Rotate right face clockwise when moving up
        }
    }

    /** Rotate a row to the right (implemented as 3x left). */
    public void rotateRowRight(int row) {
        rotateRowLeft(row);
        rotateRowLeft(row);
        rotateRowLeft(row);
    }

    /** Rotate a row to the left. */
    public void rotateRowLeft(int row) {
        // Store the row from each face in the horizontal cycle
        String[] frontRow = {faces[FRONT][row][0], faces[FRONT][row][1], faces[FRONT][row][2]};
        String[] rightRow = {faces[RIGHT][row][0], faces[RIGHT][row][1], faces[RIGHT][row][2]};
        String[] backRow = {faces[BACK][row][0], faces[BACK][row][1], faces[BACK][row][2]};
        String[] leftRow = {faces[LEFT][row][0], faces[LEFT][row][1], faces[LEFT][row][2]};

        // Cycle: front -> left -> back -> right -> front (pieces move left)
        for (int col = 0; col < 3; col++) {
            faces[LEFT][row][2 - col] = frontRow[col];      // front -> left (mirrored)
            faces[BACK][row][2 - col] = leftRow[2 - col];   // left -> back (mirrored)
            faces[RIGHT][row][col] = backRow[2 - col];      // back -> right (mirrored)
            faces[FRONT][row][col] = rightRow[col];         // right -> front
        }

        // Rotate corresponding face when rotating top/bottom rows (opposite direction)
        if (row == 0) {
            rotateFaceClockwise(TOP); // Rotate top face clockwise
        } else if (row == 2) {
            rotateFaceClockwise(BOTTOM); // Rotate bottom face clockwise
        }
    }

    /** Rotate all rows to the left. */
    public void rotateAllRowsLeft() {
        rotateRowLeft(0);
        rotateRowLeft(1);
        rotateRowLeft(2);
    }

    /** Rotate all rows to the right (implemented as 3x left). */
    public void rotateAllRowsRight() {
        rotateAllRowsLeft();
        rotateAllRowsLeft();
        rotateAllRowsLeft();
    }

    /** Rotate all columns up (implemented as individual column operations). */
    public void rotateAllColumnsUp() {
        rotateColumnUp(0);
        rotateColumnUp(1);
        rotateColumnUp(2);
    }

    /** Rotate all columns down (implemented as 3x up). */
    public void rotateAllColumnsDown() {
        rotateAllColumnsUp();
        rotateAllColumnsUp();
        rotateAllColumnsUp();
    }

    /** Rotate the front face clockwise. */
    public void rotateFrontClockwise() {
        rotateAllRowsRight();
        rotateColumnUp(2);
        rotateAllRowsLeft();
    }

    /** Rotate the front face counter-clockwise (implemented as 3x clockwise). */
    public void rotateFrontCounterClockwise() {
        rotateFrontClockwise();
        rotateFrontClockwise();
        rotateFrontClockwise();
    }

    /** Shuffle the cube by performing random moves. */
    public void shuffle() {
        Runnable[] moves = {
            () -> rotateRowLeft(0),
            () -> rotateRowLeft(1),
            () -> rotateRowLeft(2),
            () -> rotateRowRight(0),
            () -> rotateRowRight(1),
            () -> rotateRowRight(2),
            () -> rotateColumnUp(0),
            () -> rotateColumnUp(1),
            () -> rotateColumnUp(2),
            () -> rotateColumnDown(0),
            () -> rotateColumnDown(1),
            () -> rotateColumnDown(2),
            this::rotateFrontClockwise,
            this::rotateFrontCounterClockwise
        };

        // Perform 20 random moves to shuffle the cube
        for (int i = 0; i < 20; i++) {
            moves[random.nextInt(moves.length)].run();
        }
    }

    /** Result of a cube validity check. */
    public static class Validation {
        public final boolean valid;
        public final String error; // null when valid

        private Validation(boolean valid, String error) {
            this.valid = valid;
            this.error = error;
        }

        public static Validation ok() { return new Validation(true, null); }
        public static Validation fail(String error) { return new Validation(false, error); }
    }

    /**
     * Validation function to check for impossible cube states.
     * Only validates the visible corner (top-right corner where front, right and top faces meet).
     */
    public Validation validateCube() {
        // Check only the visible corner piece (should have 3 different colors)
        String[] visibleCorner = {faces[FRONT][0][2], faces[TOP][2][2], faces[RIGHT][0][0]};

        if (visibleCorner[0].equals(visibleCorner[1]) ||
            visibleCorner[0].equals(visibleCorner[2]) ||
            visibleCorner[1].equals(visibleCorner[2])) {
            return Validation.fail("Visible corner has duplicate colors: [" + String.join(", ", visibleCorner) + "]");
        }

        return Validation.ok();
    }

    /** Rotate a face clockwise. */
    public void rotateFaceClockwise(int faceIndex) {
        String[][] temp = deepCopyFace(faces[faceIndex]);

        // Rotate 90 degrees clockwise
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                faces[faceIndex][col][2 - row] = temp[row][col];
            }
        }
    }

    /** Rotate a face counter-clockwise. */
    public void rotateFaceCounterClockwise(int faceIndex) {
        String[][] temp = deepCopyFace(faces[faceIndex]);

        // Rotate 90 degrees counter-clockwise
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                faces[faceIndex][2 - col][row] = temp[row][col];
            }
        }
    }

    /** Deep copy of the current state. */
    public String[][][] getState() {
        return deepCopyFaces(faces);
    }

    /** Set the cube state (for testing). */
    public void setState(String[][][] newFaces) {
        faces = deepCopyFaces(newFaces);
    }

    /** Check if the cube is in solved state. */
    public boolean isSolved() {
        for (int faceIndex = 0; faceIndex < 6; faceIndex++) {
            String expectedColor = COLORS[faceIndex];
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    if (!faces[faceIndex][row][col].equals(expectedColor)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static String[][] deepCopyFace(String[][] face) {
        String[][] copy = new String[3][3];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(face[i], 0, copy[i], 0, 3);
        }
        return copy;
    }

    private static String[][][] deepCopyFaces(String[][][] src) {
        String[][][] copy = new String[6][3][3];
        for (int s = 0; s < 6; s++) {
            copy[s] = deepCopyFace(src[s]);
        }
        return copy;
    }

    /** Check if two states are equal. */
    public static boolean stateEquals(String[][][] a, String[][][] b) {
        for (int s = 0; s < 6; s++) {
            for (int x = 0; x < 3; x++) {
                for (int y = 0; y < 3; y++) {
                    if (!a[s][x][y].equals(b[s][x][y])) return false;
                }
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder buff = new StringBuilder();
        buff.append("    ");
        int s = TOP;
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                buff.append(colorIndex(faces[s][x][y]));
            }
            buff.append('\n');
        }
        buff.append('\n');
        for (int y = 0; y < 3; y++) {
            for (s = FRONT; s < 4; s++) {
                for (int x = 0; x < 3; x++) {
                    buff.append(colorIndex(faces[s][x][y]));
                }
                buff.append('\n');
            }
        }
        return buff.toString();
    }

    private static char colorIndex(String hex) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i].equals(hex)) return (char) ('0' + i);
        }
        return '?';
    }
}
