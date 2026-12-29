package dev.jorel.commandapi.test.wrappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import dev.jorel.commandapi.wrappers.MathOperation;

class MathOperationWrapperTests {

	@Test
	void keepsIntegerPrecisionAndOverflow() {
		assertEquals(16_777_217, MathOperation.ADD.apply(16_777_216, 1));
		assertEquals(16_777_217, MathOperation.ASSIGN.apply(0, 16_777_217));
		assertEquals(Integer.MIN_VALUE, MathOperation.ADD.apply(Integer.MAX_VALUE, 1));
	}

	@Test
	void roundsDivisionAndRemainderLikeScoreboard() {
		assertEquals(-3, MathOperation.DIVIDE.apply(-5, 2));
		assertEquals(1, MathOperation.MOD.apply(-5, 2));
		assertEquals(-1, MathOperation.MOD.apply(5, -2));
		assertEquals(-2.5f, MathOperation.DIVIDE.apply(-5f, 2f));
	}

	@Test
	void rejectsZeroDivisorsForIntegerScores() {
		assertThrows(ArithmeticException.class, () -> MathOperation.DIVIDE.apply(2, 0));
		assertThrows(ArithmeticException.class, () -> MathOperation.MOD.apply(2, 0));
	}
}
