
package org.example;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GraphPanel extends JPanel {

    // Две математические функции
    private String function1 = "sin(x)/x";
    private String function2 = "cos(x)";

    // Точка предела
    private double a = 0.0;

    // Цвета графиков
    private final Color color1 = new Color(20, 130, 90);
    private final Color color2 = new Color(45, 105, 210);

    // Центр координатной области
    private double centerX = 0.0;
    private double centerY = 0.0;

    // Размер видимой области
    private double viewWidth = 10.0;
    private double viewHeight = 10.0;

    // Последнее положение мыши
    private int lastMouseX;
    private int lastMouseY;

    public GraphPanel() {

        setPreferredSize(new Dimension(850, 550));
        setBackground(Color.WHITE);

        // Перемещение графика
        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                if (SwingUtilities.isLeftMouseButton(e)) {

                    lastMouseX = e.getX();
                    lastMouseY = e.getY();

                    setCursor(Cursor.getPredefinedCursor(
                            Cursor.MOVE_CURSOR
                    ));

                }

            }

            @Override
            public void mouseReleased(MouseEvent e) {

                setCursor(Cursor.getDefaultCursor());

            }

        });

        addMouseMotionListener(new MouseMotionAdapter() {

            @Override
            public void mouseDragged(MouseEvent e) {

                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;

                int plotWidth = getWidth() - 85;
                int plotHeight = getHeight() - 110;

                if (plotWidth <= 0 || plotHeight <= 0) {
                    return;
                }

                centerX -= dx * viewWidth / plotWidth;
                centerY += dy * viewHeight / plotHeight;

                lastMouseX = e.getX();
                lastMouseY = e.getY();

                repaint();

            }

        });

        // Масштабирование колёсиком мыши
        addMouseWheelListener(e -> zoomAt(
                e.getX(),
                e.getY(),
                e.getWheelRotation()
        ));

    }

    // Передаём две функции и точку
    public void setFunctionsAndPoint(
            String function1,
            String function2,
            double a
    ) {

        this.function1 = function1;
        this.function2 = function2;
        this.a = a;

        resetView();

    }

    // Сброс масштаба
    public void resetView() {

        centerX = a;
        centerY = 0;

        viewWidth = 10;
        viewHeight = 10;

        repaint();

    }

    // Ограничение значений
    private double clamp(double value, double min, double max) {

        return Math.max(min, Math.min(value, max));

    }

    // Масштабирование относительно курсора
    private void zoomAt(int mouseX, int mouseY, int rotation) {

        int left = 60;
        int top = 65;

        int plotWidth = getWidth() - 85;
        int plotHeight = getHeight() - 110;

        if (plotWidth <= 0 || plotHeight <= 0) {
            return;
        }

        mouseX = Math.max(left, Math.min(
                mouseX, left + plotWidth
        ));

        mouseY = Math.max(top, Math.min(
                mouseY, top + plotHeight
        ));

        double fractionX = (double) (mouseX - left) / plotWidth;
        double fractionY = (double) (mouseY - top) / plotHeight;

        double anchorX = centerX - viewWidth / 2
                + fractionX * viewWidth;

        double anchorY = centerY + viewHeight / 2
                - fractionY * viewHeight;

        double factor = Math.pow(1.15, rotation);

        double newWidth = clamp(
                viewWidth * factor, 0.0001, 1000000
        );

        double newHeight = clamp(
                viewHeight * factor, 0.0001, 1000000
        );

        centerX = anchorX - (fractionX - 0.5) * newWidth;

        centerY = anchorY - (0.5 - fractionY) * newHeight;

        viewWidth = newWidth;
        viewHeight = newHeight;

        repaint();

    }

    // Перевод координаты X в пиксели
    private int toScreenX(
            double x,
            double xMin,
            double xMax,
            int left,
            int plotWidth
    ) {

        return left + (int) Math.round(
                (x - xMin) / (xMax - xMin) * plotWidth
        );

    }

    // Перевод координаты Y в пиксели
    private int toScreenY(
            double y,
            double yMin,
            double yMax,
            int top,
            int plotHeight
    ) {

        return top + (int) Math.round(
                (yMax - y) / (yMax - yMin) * plotHeight
        );

    }

    // Выбор удобного шага сетки
    private double getNiceStep(double range) {

        double raw = range / 10;

        double power = Math.pow(
                10, Math.floor(Math.log10(raw))
        );

        double normalized = raw / power;

        double factor;

        if (normalized < 1.5) {
            factor = 1;
        } else if (normalized < 3.5) {
            factor = 2;
        } else if (normalized < 7.5) {
            factor = 5;
        } else {
            factor = 10;
        }

        return factor * power;

    }

    // Основной метод рисования
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int left = 60;
            int right = 25;
            int top = 65;
            int bottom = 45;

            int plotWidth = getWidth() - left - right;
            int plotHeight = getHeight() - top - bottom;

            if (plotWidth <= 0 || plotHeight <= 0) {
                return;
            }

            // Видимые границы
            double xMin = centerX - viewWidth / 2;
            double xMax = centerX + viewWidth / 2;

            double yMin = centerY - viewHeight / 2;
            double yMax = centerY + viewHeight / 2;

            // Заголовок и легенда
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.setColor(color1);

            if (!function1.isEmpty()) {
                g2.drawString("f1(x) = " + function1, left, 18);
            }

            g2.setColor(color2);

            if (!function2.isEmpty()) {
                g2.drawString("f2(x) = " + function2, left, 38);
            }

            // Шаг сетки
            double xStep = getNiceStep(viewWidth);
            double yStep = getNiceStep(viewHeight);

            g2.setColor(new Color(225, 225, 225));
            g2.setStroke(new BasicStroke(1));

            // Вертикальная сетка
            for (double x = Math.ceil(xMin / xStep) * xStep;
                 x <= xMax;
                 x += xStep) {

                int screenX = toScreenX(
                        x, xMin, xMax, left, plotWidth
                );

                g2.drawLine(
                        screenX, top,
                        screenX, top + plotHeight
                );

            }

            // Горизонтальная сетка
            for (double y = Math.ceil(yMin / yStep) * yStep;
                 y <= yMax;
                 y += yStep) {

                int screenY = toScreenY(
                        y, yMin, yMax, top, plotHeight
                );

                g2.drawLine(
                        left, screenY,
                        left + plotWidth, screenY
                );

            }

            // Координатные оси
            boolean showXAxis = yMin <= 0 && yMax >= 0;
            boolean showYAxis = xMin <= 0 && xMax >= 0;

            int zeroY = toScreenY(
                    0, yMin, yMax, top, plotHeight
            );

            int zeroX = toScreenX(
                    0, xMin, xMax, left, plotWidth
            );

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));

            if (showXAxis) {

                g2.drawLine(
                        left, zeroY,
                        left + plotWidth, zeroY
                );

            }

            if (showYAxis) {

                g2.drawLine(
                        zeroX, top,
                        zeroX, top + plotHeight
                );

            }

            // Подписи координат
            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            g2.setStroke(new BasicStroke(1));

            int xLabelY = showXAxis
                    ? zeroY + 16
                    : top + plotHeight + 16;

            for (double x = Math.ceil(xMin / xStep) * xStep;
                 x <= xMax;
                 x += xStep) {

                if (showYAxis && Math.abs(x) < xStep * 0.000001) {
                    continue;
                }

                int screenX = toScreenX(
                        x, xMin, xMax, left, plotWidth
                );

                g2.setColor(Color.DARK_GRAY);

                g2.drawString(
                        String.format("%.4g", x),
                        screenX - 10,
                        xLabelY
                );

            }

            int yLabelX = showYAxis
                    ? zeroX - 42
                    : left - 48;

            for (double y = Math.ceil(yMin / yStep) * yStep;
                 y <= yMax;
                 y += yStep) {

                if (showXAxis && Math.abs(y) < yStep * 0.000001) {
                    continue;
                }

                int screenY = toScreenY(
                        y, yMin, yMax, top, plotHeight
                );

                g2.setColor(Color.DARK_GRAY);

                g2.drawString(
                        String.format("%.4g", y),
                        yLabelX,
                        screenY + 4
                );

            }

            // Рисуем первую функцию
            if (!function1.isEmpty()) {

                drawFunction(
                        g2,
                        function1,
                        color1,
                        xMin, xMax,
                        yMin, yMax,
                        left, top,
                        plotWidth, plotHeight
                );

            }

            // Рисуем вторую функцию
            if (!function2.isEmpty()) {

                drawFunction(
                        g2,
                        function2,
                        color2,
                        xMin, xMax,
                        yMin, yMax,
                        left, top,
                        plotWidth, plotHeight
                );

            }

            // Вертикальная линия точки предела
            if (a >= xMin && a <= xMax) {

                int markerX = toScreenX(
                        a, xMin, xMax, left, plotWidth
                );

                g2.setColor(Color.RED);

                g2.setStroke(new BasicStroke(
                        1.5f,
                        BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_MITER,
                        10,
                        new float[]{6, 6},
                        0
                ));

                g2.drawLine(
                        markerX, top,
                        markerX, top + plotHeight
                );

                g2.drawString(
                        "a = " + a,
                        markerX + 5,
                        top + 55
                );

            }

            g2.setColor(Color.BLACK);

            g2.drawString(
                    "X",
                    left + plotWidth - 10,
                    (showXAxis ? zeroY : top + plotHeight) - 8
            );

            g2.drawString("Y", left + 5, top + 12);

        } finally {

            g2.dispose();

        }

    }

    // Построение одной функции
    private void drawFunction(
            Graphics2D g2,
            String function,
            Color color,
            double xMin,
            double xMax,
            double yMin,
            double yMax,
            int left,
            int top,
            int plotWidth,
            int plotHeight
    ) {

        try {

            Expression expression = new ExpressionBuilder(function)
                    .variable("x")
                    .build();

            g2.setColor(color);
            g2.setStroke(new BasicStroke(2));

            int samples = 2400;

            boolean previousValid = false;

            int previousX = 0;
            int previousY = 0;

            for (int i = 0; i <= samples; i++) {

                double x = xMin + (xMax - xMin) * i / samples;

                double y;

                try {

                    expression.setVariable("x", x);
                    y = expression.evaluate();

                } catch (RuntimeException e) {

                    previousValid = false;
                    continue;

                }

                // Пропускаем бесконечности и невидимые значения
                if (!Double.isFinite(y) || y < yMin || y > yMax) {

                    previousValid = false;
                    continue;

                }

                int screenX = toScreenX(
                        x, xMin, xMax, left, plotWidth
                );

                int screenY = toScreenY(
                        y, yMin, yMax, top, plotHeight
                );

                // Соединяем соседние точки
                if (previousValid &&
                        Math.abs(screenY - previousY) < plotHeight * 0.5) {

                    g2.drawLine(
                            previousX, previousY,
                            screenX, screenY
                    );

                }

                previousX = screenX;
                previousY = screenY;

                previousValid = true;

            }

        } catch (RuntimeException e) {

            g2.setColor(Color.RED);

            g2.drawString(
                    "Ошибка построения: " + function,
                    left,
                    top + 30
            );

        }

    }

}
