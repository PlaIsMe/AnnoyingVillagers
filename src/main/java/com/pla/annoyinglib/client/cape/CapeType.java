package com.pla.annoyinglib.client.cape;

/** Physical dimensions are in blocks. This is a cloth profile, not an item or network registry. */
public record CapeType(int columns, int rows, double width, double length,
                       double gravity, double bendStiffness, double wind) {
    public CapeType {
        if (columns < 2 || columns > 24 || rows < 2 || rows > 32
                || !Double.isFinite(width) || !Double.isFinite(length) || !Double.isFinite(gravity)
                || !Double.isFinite(bendStiffness) || !Double.isFinite(wind)
                || width <= 0 || length <= 0 || gravity <= 0
                || bendStiffness < 0 || bendStiffness > 1 || wind < 0) {
            throw new IllegalArgumentException("Invalid cape cloth profile");
        }
    }
}
