package dev.jorel.commandapi.test.wrappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import dev.jorel.commandapi.wrappers.MathOperation;

class MathOperationWrapperTests {
	// The integer math here is supposed to align with what you get when using the `/scoreboard players operate command`

	@Test
	void keepsIntegerPrecisionAndOverflow() {
		// Integer precision
		assertEquals(16_777_217, MathOperation.ADD.apply(16_777_216, 1));
		assertEquals(16_777_217, MathOperation.ASSIGN.apply(0, 16_777_217));
		assertEquals(16_777_217, MathOperation.MAX.apply(0, 16_777_217));

		// Note that float math would have rounded at this magnitude
		assertEquals(16_777_216f, MathOperation.ADD.apply(16_777_216f, 1f));
		assertEquals(16_777_216f, MathOperation.ASSIGN.apply(0f, 16_777_217f));
		assertEquals(16_777_216f, MathOperation.MAX.apply(0, 16_777_216f));

		// Overflow in both directions
		assertEquals(Integer.MIN_VALUE, MathOperation.ADD.apply(Integer.MAX_VALUE, 1));
		assertEquals(Integer.MAX_VALUE, MathOperation.SUBTRACT.apply(Integer.MIN_VALUE, 1));
	}

	@Test
	void roundsDivisionAndRemainderLikeScoreboard() {
		// Division rounds in the negative direction
		assertEquals(2, MathOperation.DIVIDE.apply(5, 2));
		assertEquals(-3, MathOperation.DIVIDE.apply(-5, 2));
		assertEquals(-3, MathOperation.DIVIDE.apply(5, -2));
		assertEquals(2, MathOperation.DIVIDE.apply(-5, -2));

		assertEquals(2, MathOperation.DIVIDE.apply(7, 3));
		assertEquals(-3, MathOperation.DIVIDE.apply(-7, 3));
		assertEquals(-3, MathOperation.DIVIDE.apply(7, -3));
		assertEquals(2, MathOperation.DIVIDE.apply(-7, -3));

		// The scoreboard can't use floats, but we provide an overload for that
		assertEquals(2.5f, MathOperation.DIVIDE.apply(5f, 2f));
		assertEquals(-2.5f, MathOperation.DIVIDE.apply(-5f, 2f));

		// Modulo matches sign of the divisor
		assertEquals(1, MathOperation.MOD.apply(5, 2));
		assertEquals(1, MathOperation.MOD.apply(-5, 2));
		assertEquals(-1, MathOperation.MOD.apply(5, -2));
		assertEquals(-1, MathOperation.MOD.apply(-5, -2));

		assertEquals(1, MathOperation.MOD.apply(4, 3));
		assertEquals(2, MathOperation.MOD.apply(-4, 3));
		assertEquals(-2, MathOperation.MOD.apply(4, -3));
		assertEquals(-1, MathOperation.MOD.apply(-4, -3));
	}

	@Test
	void rejectsZeroDivisorsForIntegerScores() {
		// Ints cannot divide by 0
		assertThrows(ArithmeticException.class, () -> MathOperation.DIVIDE.apply(2, 0));
		assertThrows(ArithmeticException.class, () -> MathOperation.MOD.apply(2, 0));

		// Floats can divide by 0
		assertEquals(Double.POSITIVE_INFINITY, MathOperation.DIVIDE.apply(2f, 0f));
		assertEquals(Double.NEGATIVE_INFINITY, MathOperation.DIVIDE.apply(-2f, 0f));
		assertEquals(Double.NaN, MathOperation.DIVIDE.apply(0f, 0f));
	}
}
