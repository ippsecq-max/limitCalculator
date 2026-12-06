
package org.example;

import javax.swing.*;
import java.awt.*;
import net.objecthunter.exp4j.ExpressionBuilder;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> createWindow());

    }

    public static void createWindow() {

        // Главное окно
        JFrame frame = new JFrame("Limit Calculator");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        // Панель управления
        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 10)
        );

        // Поля для функций
        JTextField function1Field = new JTextField(
                "sin(x)/x", 12
        );

        JTextField function2Field = new JTextField(
                "cos(x)", 12
        );

        // Поле для точки
        JTextField pointField = new JTextField("0", 6);

        // Кнопки
        JButton calculateButton = new JButton(
                "Построить графики"
        );

        JButton resetButton = new JButton(
                "Сбросить масштаб"
        );

        // Добавляем элементы управления
        controls.add(new JLabel("f1(x) ="));
        controls.add(function1Field);

        controls.add(new JLabel("f2(x) ="));
        controls.add(function2Field);

        controls.add(new JLabel("x →"));
        controls.add(pointField);

        controls.add(calculateButton);
        controls.add(resetButton);

        // Создаём графическую панель
        GraphPanel graphPanel = new GraphPanel();

        // Обработка построения графиков
        calculateButton.addActionListener(e -> {

            String function1 = function1Field.getText().trim();
            String function2 = function2Field.getText().trim();

            try {

                // Получаем точку
                double a = Double.parseDouble(
                        pointField.getText()
                                .trim()
                                .replace(',', '.')
                );

                if (!Double.isFinite(a)) {
                    throw new NumberFormatException();
                }



                // Проверяем первую функцию
                if (!function1.isEmpty()) {
                    new ExpressionBuilder(function1)
                            .variable("x")
                            .build();
                }

                // Проверяем вторую функцию
                if (!function2.isEmpty()) {
                    new ExpressionBuilder(function2)
                            .variable("x")
                            .build();
                }

                // Должна быть введена хотя бы одна функция
                if (function1.isEmpty() && function2.isEmpty()) {

                    JOptionPane.showMessageDialog(
                            frame,
                            "Введите хотя бы одну функцию!",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                // Обновляем графики
                graphPanel.setFunctionsAndPoint(
                        function1,
                        function2,
                        a
                );

                // Вычисляем предел первой функции
                if (!function1.isEmpty()) {

                    System.out.println("\n=== ПЕРВАЯ ФУНКЦИЯ ===");

                    LimitCalculator.calculateLimit(
                            function1, a
                    );

                }

                // Вычисляем предел второй функции
                if (!function2.isEmpty()) {

                    System.out.println("\n=== ВТОРАЯ ФУНКЦИЯ ===");

                    LimitCalculator.calculateLimit(
                            function2, a
                    );

                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Неправильно введена точка!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE
                );

            } catch (RuntimeException ex) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Ошибка в математической функции!\n"
                                + "Проверьте правильность записи.",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE
                );

            }

        });

        // Сброс масштаба
        resetButton.addActionListener(e -> {

            graphPanel.resetView();

        });

        // Размещаем элементы
        frame.add(controls, BorderLayout.NORTH);
        frame.add(graphPanel, BorderLayout.CENTER);

        // Настраиваем окно
        frame.pack();

        frame.setMinimumSize(new Dimension(950, 650));

        frame.setLocationRelativeTo(null);

        frame.setVisible(true);

    }

}
