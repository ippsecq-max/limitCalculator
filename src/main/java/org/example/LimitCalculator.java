package org.example;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class LimitCalculator {

    // Вычисляем значение функции в конкретной точке
    public static double calculateFunction(String function, double x) {

        Expression expression = new ExpressionBuilder(function)
                .variable("x")
                .build();

        expression.setVariable("x", x);

        return expression.evaluate();
    }

    // Проверяем, стабилизируются ли значения функции
    public static boolean isStable(double[] values) {

        int n = values.length;

        double first = values[n - 3];
        double second = values[n - 2];
        double third = values[n - 1];

        // Проверяем, что значения являются конечными
        if (!Double.isFinite(first) ||
                !Double.isFinite(second) ||
                !Double.isFinite(third)) {

            return false;
        }

        double tolerance = 0.000001 * Math.max(1.0, Math.abs(third));

        // Сравниваем последние три значения
        return Math.abs(second - first) <= tolerance &&
                Math.abs(third - second) <= tolerance;
    }

    // Исследуем предел функции
    public static void calculateLimit(String function, double a) {

        int steps = 8;

        double[] leftValues = new double[steps];
        double[] rightValues = new double[steps];

        System.out.println("Функция: " + function);
        System.out.println("Точка: " + a);

        try {

            // Исследуем приближение слева
            System.out.println("\nПриближение слева:");

            for (int i = 1; i <= steps; i++) {

                double h = Math.pow(10, -i);
                double x = a - h;

                double y = calculateFunction(function, x);

                leftValues[i - 1] = y;

                System.out.println("x = " + x + "   f(x) = " + y);
            }

            // Исследуем приближение справа
            System.out.println("\nПриближение справа:");

            for (int i = 1; i <= steps; i++) {

                double h = Math.pow(10, -i);
                double x = a + h;

                double y = calculateFunction(function, x);

                rightValues[i - 1] = y;

                System.out.println("x = " + x + "   f(x) = " + y);
            }

        } catch (RuntimeException e) {

            System.out.println("Ошибка вычисления функции!");
            return;
        }

        // Проверяем стабилизацию значений
        boolean leftStable = isStable(leftValues);
        boolean rightStable = isStable(rightValues);

        System.out.println("\nРЕЗУЛЬТАТ:");

        if (!leftStable || !rightStable) {

            System.out.println(
                    "Не удалось подтвердить существование конечного предела."
            );

            System.out.println(
                    "Возможно, предел бесконечный или не существует."
            );

            return;
        }

        // Получаем последние значения слева и справа
        double leftLimit = leftValues[steps - 1];
        double rightLimit = rightValues[steps - 1];

        System.out.println("Предел слева приблизительно: " + leftLimit);
        System.out.println("Предел справа приблизительно: " + rightLimit);

        // Сравниваем односторонние пределы
        double difference = Math.abs(leftLimit - rightLimit);

        double tolerance = 0.00001 *
                Math.max(1.0, Math.max(
                        Math.abs(leftLimit),
                        Math.abs(rightLimit)
                ));

        if (difference <= tolerance) {

            double limit = (leftLimit + rightLimit) / 2.0;

            System.out.println("Предел существует!");
            System.out.println("Приблизительное значение: " + limit);

        } else {

            System.out.println(
                    "Двусторонний предел не существует!"
            );
        }
    }
}
