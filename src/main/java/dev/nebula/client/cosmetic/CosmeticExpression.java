package dev.nebula.client.cosmetic;

/** Arithmetic expressions used by custom cosmetic models. No script engine required. */
final class CosmeticExpression {
    private final String s;
    private final double t, amp, side, f;
    private int i;
    private CosmeticExpression(String s, double t, double amp, double side, double f) {
        this.s = s; this.t = t; this.amp = amp; this.side = side; this.f = f;
    }
    static float eval(String s, float t, float amp, float side, float f) {
        if (s == null || s.length() > 512) throw new IllegalArgumentException("Invalid expression");
        CosmeticExpression p = new CosmeticExpression(s, t, amp, side, f);
        double v = p.sum(0); p.space();
        if (p.i != s.length() || !Double.isFinite(v) || Math.abs(v) > 1000000)
            throw new IllegalArgumentException("Invalid expression: " + s);
        return (float)v;
    }
    private void space() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
    private boolean take(char c) { space(); if (i < s.length() && s.charAt(i) == c) { i++; return true; } return false; }
    private void need(char c) { if (!take(c)) throw new IllegalArgumentException("Expected " + c); }
    private double sum(int d) {
        double v = product(d);
        while (true) { if (take('+')) v += product(d); else if (take('-')) v -= product(d); else return v; }
    }
    private double product(int d) {
        double v = atom(d);
        while (true) { if (take('*')) v *= atom(d); else if (take('/')) v /= atom(d); else return v; }
    }
    private double atom(int d) {
        if (d > 32) throw new IllegalArgumentException("Expression too deep");
        if (take('-')) return -atom(d+1);
        if (take('+')) return atom(d+1);
        if (take('(')) { double v = sum(d+1); need(')'); return v; }
        space(); int start = i;
        while (i < s.length() && Character.isLetter(s.charAt(i))) i++;
        if (i > start) {
            String n = s.substring(start,i);
            return switch(n) {
                case "t" -> t; case "amp" -> amp; case "side" -> side; case "F" -> f;
                case "sin" -> { need('('); double v = sum(d+1); need(')'); yield Math.sin(v); }
                case "lerp" -> { need('('); double a=sum(d+1); need(','); double b=sum(d+1); need(','); double c=sum(d+1); need(')'); yield b+(c-b)*a; }
                default -> throw new IllegalArgumentException("Unknown variable: " + n);
            };
        }
        while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i)=='.')) i++;
        if (i == start) throw new IllegalArgumentException("Expected number");
        return Double.parseDouble(s.substring(start,i));
    }
}
