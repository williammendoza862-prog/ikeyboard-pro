package com.william.ikeyboard;

import java.util.Locale;

public final class CalculatorEngine {
    private CalculatorEngine() {}

    public static double evaluate(String expression, boolean radians) {
        if (expression == null || expression.trim().isEmpty()) return 0.0;
        String normalized = expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("π", "pi")
                .replace("√(", "sqrt(")
                .replace(" ", "");
        Parser parser = new Parser(normalized, radians);
        double result = parser.parse();
        return Double.isFinite(result) ? result : Double.NaN;
    }

    private static final class Parser {
        private final String input;
        private final boolean radians;
        private int pos = 0;

        Parser(String input, boolean radians) {
            this.input = input.toLowerCase(Locale.ROOT);
            this.radians = radians;
        }

        double parse() {
            double value = expression();
            whitespace();
            if (pos != input.length()) throw new IllegalArgumentException("Expresión no válida");
            return value;
        }

        private void whitespace() {
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) pos++;
        }

        private boolean take(char c) {
            whitespace();
            if (pos < input.length() && input.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        private double expression() {
            double value = term();
            while (true) {
                if (take('+')) value += term();
                else if (take('-')) value -= term();
                else return value;
            }
        }

        private double term() {
            double value = power();
            while (true) {
                if (take('*')) value *= power();
                else if (take('/')) value /= power();
                else if (take('%')) value %= power();
                else return value;
            }
        }

        private double power() {
            double value = unary();
            if (take('^')) value = Math.pow(value, power());
            return value;
        }

        private double unary() {
            if (take('+')) return unary();
            if (take('-')) return -unary();
            double value = atom();
            while (take('!')) {
                if (value < 0 || value > 170 || value != Math.floor(value))
                    throw new IllegalArgumentException("Factorial no válido");
                double result = 1.0;
                for (int i = 2; i <= (int)value; i++) result *= i;
                value = result;
            }
            return value;
        }

        private double atom() {
            whitespace();
            if (take('(')) {
                double value = expression();
                if (!take(')')) throw new IllegalArgumentException("Falta )");
                return value;
            }

            if (pos < input.length() && (Character.isDigit(input.charAt(pos)) || input.charAt(pos) == '.')) {
                int start = pos;
                while (pos < input.length() && (Character.isDigit(input.charAt(pos)) || input.charAt(pos) == '.')) pos++;
                return Double.parseDouble(input.substring(start, pos));
            }

            if (pos < input.length() && Character.isLetter(input.charAt(pos))) {
                int start = pos;
                while (pos < input.length() && Character.isLetter(input.charAt(pos))) pos++;
                String name = input.substring(start, pos);
                if ("pi".equals(name)) return Math.PI;
                if ("e".equals(name)) return Math.E;
                if (!take('(')) throw new IllegalArgumentException("Falta (");
                double x = expression();
                if (!take(')')) throw new IllegalArgumentException("Falta )");
                double angle = radians ? x : Math.toRadians(x);
                switch (name) {
                    case "sin": return Math.sin(angle);
                    case "cos": return Math.cos(angle);
                    case "tan": return Math.tan(angle);
                    case "asin": return radians ? Math.asin(x) : Math.toDegrees(Math.asin(x));
                    case "acos": return radians ? Math.acos(x) : Math.toDegrees(Math.acos(x));
                    case "atan": return radians ? Math.atan(x) : Math.toDegrees(Math.atan(x));
                    case "sqrt": return Math.sqrt(x);
                    case "cbrt": return Math.cbrt(x);
                    case "log": return Math.log10(x);
                    case "ln": return Math.log(x);
                    case "abs": return Math.abs(x);
                    case "exp": return Math.exp(x);
                    default: throw new IllegalArgumentException("Función desconocida");
                }
            }
            throw new IllegalArgumentException("Valor no válido");
        }
    }
}
