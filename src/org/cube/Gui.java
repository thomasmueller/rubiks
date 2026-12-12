package org.cube;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Gui class - extends Cube with a Swing display and drag interactions.
 * Ported from docs/js/cube-ui.js (the original SVG/DOM version).
 */
public class Gui extends Cube {
    private static final int CUBE_SIZE = 60;
    private static final int SPACING = 2;
    private static final int OFFSET = CUBE_SIZE / 2; // parallelogram depth
    private static final int MIN_DRAG = 20;

    private final JFrame frame;
    private final CubePanel panel;

    // Drag tracking state (mirrors the JS implementation)
    private boolean isDragging = false;
    private int dragStartRow = -1;
    private int dragStartCol = -1;
    private double dragStartX, dragStartY;
    private double dragCurrentX, dragCurrentY;

    public Gui() {
        frame = new JFrame("Rubik's Cube");
        panel = new CubePanel();

        JButton shuffleBtn = new JButton("Shuffle");
        shuffleBtn.addActionListener(e -> { shuffle(); panel.repaint(); });
        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> { init(); panel.repaint(); });
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(shuffleBtn);
        buttons.add(resetBtn);

        JPanel root = new JPanel(new BorderLayout());
        root.add(panel, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(root);
        installDragHandlers();
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void show() {
        frame.setVisible(true);
    }

    // Cube geometry, shared by painting and mouse handling
    private int squareSize() { return CUBE_SIZE + SPACING; } // 62 pixels
    private int originX() { return (panel.getWidth() - 3 * squareSize()) / 2 - OFFSET; }
    private int originY() { return (panel.getHeight() - 3 * squareSize()) / 2 + OFFSET; }

    // ------------------------------------------------------------------
    // Painting (port of drawCube / createSquare / createRightFace / createTopFace)
    // ------------------------------------------------------------------

    private class CubePanel extends JPanel {
        CubePanel() {
            setBackground(new Color(0x2b2b2b));
            setPreferredSize(new Dimension(560, 460));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int squareSize = squareSize();
                int startX = originX();
                int startY = originY();
                int offset = OFFSET;

                // Front face (3x3 grid)
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        int x = startX + col * squareSize;
                        int y = startY + row * squareSize;
                        g2.setColor(Color.decode(faces[FRONT][row][col]));
                        g2.fillRect(x, y, CUBE_SIZE, CUBE_SIZE);
                        g2.setColor(new Color(0x333333));
                        g2.drawRect(x, y, CUBE_SIZE - 1, CUBE_SIZE - 1);
                    }
                }

                // Right face (3x3 grid, with 3D effect)
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        int x = startX + 3 * squareSize + col * offset;
                        int y = startY + row * squareSize - col * offset;
                        Polygon poly = new Polygon();
                        poly.addPoint(x, y);
                        poly.addPoint(x + offset, y - offset);
                        poly.addPoint(x + offset, y + CUBE_SIZE - offset);
                        poly.addPoint(x, y + CUBE_SIZE);
                        g2.setColor(Color.decode(faces[RIGHT][row][col]));
                        g2.fillPolygon(poly);
                        g2.setColor(new Color(0x333333));
                        g2.drawPolygon(poly);
                    }
                }

                // Top face (3x3 grid, with 3D effect); row order reversed for display
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        int x = startX + col * squareSize + row * offset;
                        int y = startY - offset - row * offset + (squareSize / 2);
                        Polygon poly = new Polygon();
                        poly.addPoint(x, y);
                        poly.addPoint(x + CUBE_SIZE, y);
                        poly.addPoint(x + CUBE_SIZE + offset, y - offset);
                        poly.addPoint(x + offset, y - offset);
                        g2.setColor(Color.decode(faces[TOP][2 - row][col]));
                        g2.fillPolygon(poly);
                        g2.setColor(new Color(0x333333));
                        g2.drawPolygon(poly);
                    }
                }
            } finally {
                g2.dispose();
            }
        }
    }

    // ------------------------------------------------------------------
    // Drag handling (port of handleDragStart / addGlobalDragListeners /
    // handleDragMove / handleDragEnd / processDrag)
    // ------------------------------------------------------------------

    private void installDragHandlers() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                isDragging = true;
                dragStartX = e.getX();
                dragStartY = e.getY();
                dragCurrentX = dragStartX;
                dragCurrentY = dragStartY;
                // Determine which front-face cell was pressed (row/col), if any
                int squareSize = squareSize();
                int startX = originX();
                int startY = originY();
                int col = (int) Math.floor((e.getX() - startX) / squareSize);
                int row = (int) Math.floor((e.getY() - startY) / squareSize);
                if (row >= 0 && row < 3 && col >= 0 && col < 3) {
                    dragStartRow = row;
                    dragStartCol = col;
                } else {
                    isDragging = false; // click outside the front face: ignore
                }
            }
        });

        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!isDragging) return;
                dragCurrentX = e.getX();
                dragCurrentY = e.getY();
            }
        });

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (!isDragging) return;
                isDragging = false;
                dragCurrentX = e.getX();
                dragCurrentY = e.getY();
                processDrag();
                panel.repaint();
            }
        });
    }

    private void processDrag() {
        double deltaX = dragCurrentX - dragStartX;
        double deltaY = dragCurrentY - dragStartY;

        // Check for significant movement
        if (Math.abs(deltaX) < MIN_DRAG && Math.abs(deltaY) < MIN_DRAG) return;

        // Calculate movement in squares by dividing by square width
        int dragX = (int) Math.round(deltaX / squareSize());
        int dragY = (int) Math.round(deltaY / squareSize());

        if (dragX == 0 && dragY == 0) return;

        System.out.println("dragX: " + dragX + " dragY: " + dragY);

        // Apply rotation logic (same as the JS processDrag)
        if (dragX == 0) {
            // Column rotation
            if (dragY > 0) {
                rotateColumnDown(dragStartCol);
            } else {
                rotateColumnUp(dragStartCol);
            }
        } else if (dragY == 0) {
            // Row rotation
            if (dragX > 0) {
                rotateRowRight(dragStartRow);
            } else {
                rotateRowLeft(dragStartRow);
            }
        } else {
            // Front face rotation
            if (dragX > 1 && dragY > 1) {
                rotateFrontClockwise();
            } else if (dragX < -1 && dragY < -1) {
                rotateFrontCounterClockwise();
            }
        }
    }

    // ------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Gui().show());
    }
}
