package io.github.raphaelgeiling.hausstudio.core.geometry;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PointTest {

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsInvalidCoordinates(double value) {
        assertThrows(IllegalArgumentException.class, () -> new Point(value, 0));
        assertThrows(IllegalArgumentException.class, () -> new Point(0, value));
    }
}
