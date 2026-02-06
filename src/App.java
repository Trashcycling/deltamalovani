import models.Line;
import models.Point;
import rasterizers.Rasterizer;
import rasterizers.TrivialRasterizer;
import rasters.Raster;
import rasters.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

public class App {

    private final JPanel panel;
    private final Raster raster;
    private Rasterizer rasterizer;
    private MouseAdapter mouseAdapter;
    private KeyAdapter keyAdapter;

    private Point startPoint;
    private Point currentPoint;
    private boolean isDragging;
    private boolean ctrlPressed;
    private boolean shiftPressed;

    private static double SNAP_ANGLE = 45.0;

    private final List<LineWithStyle> savedLines = new ArrayList<>();

    private static class LineWithStyle {
        Line line;
        boolean dotted;

        LineWithStyle(Line line, boolean dotted) {
            this.line = line;
            this.dotted = dotted;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App(1200, 900).start());
    }

    public void clear(int color) {
        raster.setClearColor(color);
        raster.clear();
    }

    public void present(Graphics graphics) {
        raster.repaint(graphics);
    }

    public void start() {
        clear(0xaaaaaa);
        panel.repaint();
    }

    public App(int width, int height) {
        JFrame frame = new JFrame();

        frame.setLayout(new BorderLayout());

        frame.setTitle("Delta : " + this.getClass().getName());
        frame.setResizable(true);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        raster = new RasterBufferedImage(width, height);

        panel = new JPanel() {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                present(g);
            }
        };
        panel.setPreferredSize(new Dimension(width, height));

        frame.add(panel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);

        panel.requestFocus();
        panel.requestFocusInWindow();
        rasterizer = new TrivialRasterizer(raster, Color.CYAN);

        createMouseAdapter();
        createKeyAdapter();

        panel.addMouseListener(mouseAdapter);
        panel.addMouseMotionListener(mouseAdapter);
        panel.addKeyListener(keyAdapter);

        panel.setFocusable(true);
    }

    private Point snapToAngle(Point start, Point end) {
        int dx = end.getX() - start.getX();
        int dy = end.getY() - start.getY();

        double angle = Math.toDegrees(Math.atan2(dy, dx));
        double snappedAngle = Math.round(angle / SNAP_ANGLE) * SNAP_ANGLE;

        double length = Math.sqrt(dx * dx + dy * dy);

        int newX = start.getX() + (int) Math.round(length * Math.cos(Math.toRadians(snappedAngle)));
        int newY = start.getY() + (int) Math.round(length * Math.sin(Math.toRadians(snappedAngle)));

        return new Point(newX, newY);
    }

    private void createMouseAdapter() {
        mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startPoint = new Point(e.getX(), e.getY());
                currentPoint = new Point(e.getX(), e.getY());
                isDragging = true;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (startPoint != null) {
                    Point endPoint = new Point(e.getX(), e.getY());

                    if (shiftPressed) {
                        endPoint = snapToAngle(startPoint, endPoint);
                    }

                    Line line = new Line(startPoint, endPoint);
                    savedLines.add(new LineWithStyle(line, ctrlPressed));

                    isDragging = false;
                    startPoint = null;
                    currentPoint = null;

                    redrawAll();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (isDragging && startPoint != null) {
                    currentPoint = new Point(e.getX(), e.getY());
                    redrawAll();
                }
            }
        };
    }

    private void createKeyAdapter() {
        keyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    ctrlPressed = true;
                    if (isDragging) {
                        redrawAll();
                    }
                }

                if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
                    shiftPressed = true;
                    if (isDragging) {
                        redrawAll();
                    }
                }

                if (e.getKeyCode() == KeyEvent.VK_C) {
                    savedLines.clear();
                    startPoint = null;
                    currentPoint = null;
                    isDragging = false;
                    redrawAll();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
                    ctrlPressed = false;
                    if (isDragging) {
                        redrawAll();
                    }
                }

                if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
                    shiftPressed = false;
                    if (isDragging) {
                        redrawAll();
                    }
                }
            }
        };
    }

    private void redrawAll() {
        clear(0xaaaaaa);

        rasterizer.setColor(Color.CYAN);
        for (LineWithStyle ls : savedLines) {
            rasterizer.rasterize(ls.line, ls.dotted);
        }

        if (isDragging && startPoint != null && currentPoint != null) {
            rasterizer.setColor(Color.RED);
               Point endPoint = currentPoint;
            if (shiftPressed) {
                endPoint = snapToAngle(startPoint, currentPoint);
            }
            Line previewLine = new Line(startPoint, endPoint);
            rasterizer.rasterize(previewLine, ctrlPressed);
        }

        panel.repaint();
    }
}