package com.jd.calc.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.jd.calc.base.BaseTest;
import com.jd.calc.pages.CalculatorPage;

public class CalculatorTest extends BaseTest{
	private CalculatorPage calc;
	
	@BeforeEach
	void init() {
		calc = new CalculatorPage(driver);
	}
	
	@Test
	@DisplayName("Initial state shows 0 and empty expression")
	void initialState() {
		assertEquals("0", calc.display());
		assertEquals("", calc.expression());
	}
	
	@Nested
    @DisplayName("Arithmetic")
	class Arithmatic {
		@ParameterizedTest(name = "{0} {1} {2} = {3}")
		@CsvSource({
            "7,   add,       5,   12",
            "10,  subtract,  4,   6",
            "6,   multiply,  7,   42",
            "20,  divide,    4,   5",
            "2.5, add,       0.5, 3",
            "0.1, add,       0.2, 0.3",    // floating-point rounding handled
            "5,   subtract,  8,   -3",     // negative result
            "9,   divide,    3,   3",
            "0,   multiply,  99,  0"
		})
		
		void basicOperations(String a, String op, String b, String expected) {
			assertEquals(expected, calc.calculate(a, op, b));
		}
		
		
		@Test
		@DisplayName("Expression line shows the evaluated equation")
		void expressionAfterEquals() {
			calc.calculate("12", "add", "8");
			assertEquals("12 + 8 =", calc.expression());
		}
		
		@Test
        @DisplayName("Chained operations evaluate left to right: 2 + 3 × 4 = 20")
		void chainedOperations() {
			calc.enter("2").add().enter("3").multiply();
			assertEquals("5", calc.display());
			calc.enter("4").equals();
			assertEquals("20", calc.display());
		}
		
		@Test
        @DisplayName("Changing operator before second operand replaces it")
        void operatorReplacement() {
            calc.enter("9").add().subtract().enter("4").equals();
            assertEquals("5", calc.display());          // 9 - 4
        }
	}
	
	@Nested
    @DisplayName("Input handling")
    class InputHandling {
		@Test
		void leadingZerosAreCollapsed() {
			calc.press("0").press("0").press("5");
			assertEquals("5", calc.display());
		}
		
		@Test
		void onlyOneDecimalPointAllowed() {
			calc.enter("1.2.3");
			assertEquals("1.23", calc.display());
		}
		
		@Test
        void decimalFirstGivesZeroPoint() {
			calc.press("decimal").press("5");
			assertEquals("0.5", calc.display());
		}
		
		@Test
        void digitAfterResultStartsNewNumber() {
			calc.calculate("2", "add", "3");
            calc.enter("7");
            assertEquals("7", calc.display());
		}
		
		@Test
        void operatorAfterResultContinuesFromResult() {
            calc.calculate("2", "add", "3");
            calc.multiply().enter("4").equals();
            assertEquals("20", calc.display());
        }

        @Test
        void inputIsCappedAt15Digits() {
            calc.enter("12345678901234567890");
            assertEquals("123456789012345", calc.display());
        }

        @Test
        void equalsWithoutOperatorDoesNothing() {
            calc.enter("42").equals();
            assertEquals("42", calc.display());
        }
	}
	
	@Nested
    @DisplayName("Clear and delete")
    class ClearAndDelete {
		
		@Test
		void deleteRemovesLastDigit() {
			calc.enter("123").delete();
			assertEquals("12", calc.display());
		}
		
		@Test
        void deleteOnSingleDigitResetsToZero() {
            calc.enter("7").delete();
            assertEquals("0", calc.display());
        }
		
		@Test
		void clearResetsEverything() {
			calc.enter("8").add().enter("2").clear();
			assertEquals("0", calc.display());
            assertEquals("", calc.expression());
            calc.enter("3").equals();                   // no pending operator
            assertEquals("3", calc.display());
		}
	}
	
	@Nested
    @DisplayName("Error handling")
    class ErrorHandling {
		@Test
        void divisionByZeroShowsError() {
            assertEquals("Error", calc.calculate("5", "divide", "0"));
        }

        @Test
        void errorBlocksOperators() {
            calc.calculate("5", "divide", "0");
            calc.add();
            assertEquals("Error", calc.display());
        }

        @Test
        void digitAfterErrorRecovers() {
            calc.calculate("5", "divide", "0");
            calc.enter("9");
            assertEquals("9", calc.display());
        }

        @Test
        void clearRecoversFromError() {
            calc.calculate("5", "divide", "0");
            calc.clear();
            assertEquals("0", calc.display());
        }

        @Test
        void chainedDivisionByZeroShowsError() {
            calc.enter("8").divide().enter("0").add();   // chain triggers evaluation
            assertEquals("Error", calc.display());
        }
	}
	
	@Nested
    @DisplayName("Keyboard support")
    class Keyboard {

        @Test
        void typingExpressionAndEnter() {
            calc.type("12*3").typeEnter();
            assertEquals("36", calc.display());
        }

        @Test
        void backspaceDeletes() {
            calc.type("45").typeBackspace();
            assertEquals("4", calc.display());
        }

        @Test
        void escapeClears() {
            calc.type("9+1").typeEscape();
            assertEquals("0", calc.display());
        }
    }
}
