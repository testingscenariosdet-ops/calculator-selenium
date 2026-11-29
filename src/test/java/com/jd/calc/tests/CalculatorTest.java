
package com.jd.calc.tests;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.jd.calc.base.BaseTest;
import com.jd.calc.pages.CalculatorPage;

public class CalculatorTest extends BaseTest {

    private CalculatorPage calc;

    @BeforeMethod
    public void init() {
        calc = new CalculatorPage(driver);
    }

    // --------------------------------------------------
    // INITIAL STATE
    // --------------------------------------------------

    @Test(description = "Initial state shows 0 and empty expression")
    public void initialState() {
        assertEquals(calc.display(), "0");
        assertEquals(calc.expression(), "");
    }

    // --------------------------------------------------
    // ARITHMETIC OPERATIONS
    // --------------------------------------------------

    @DataProvider(name = "arithmeticData")
    public Object[][] arithmeticData() {
        return new Object[][] {
            {"7", "add", "5", "12"},
            {"10", "subtract", "4", "6"},
            {"6", "multiply", "7", "42"},
            {"20", "divide", "4", "5"},
            {"2.5", "add", "0.5", "3"},
            {"0.1", "add", "0.2", "0.3"},
            {"5", "subtract", "8", "-3"},
            {"9", "divide", "3", "3"},
            {"0", "multiply", "99", "0"}
        };
    }

    @Test(
        dataProvider = "arithmeticData",
        description = "Verify basic arithmetic operations"
    )
    public void basicOperations(
            String a,
            String op,
            String b,
            String expected) {

        assertEquals(calc.calculate(a, op, b), expected);
    }

    @Test(description = "Expression line shows the evaluated equation")
    public void expressionAfterEquals() {
        calc.calculate("12", "add", "8");

        assertEquals(calc.expression(), "12 + 8 =");
    }

    @Test(description = "Chained operations evaluate left to right")
    public void chainedOperations() {

        calc.enter("2").add().enter("3").multiply();

        assertEquals(calc.display(), "5");

        calc.enter("4").equals();

        assertEquals(calc.display(), "20");
    }

    @Test(description = "Changing operator before second operand replaces it")
    public void operatorReplacement() {

        calc.enter("9").add().subtract().enter("4").equals();

        assertEquals(calc.display(), "5");
    }

    // --------------------------------------------------
    // INPUT HANDLING
    // --------------------------------------------------

    @Test(description = "Leading zeros are collapsed")
    public void leadingZerosAreCollapsed() {

        calc.press("0").press("0").press("5");

        assertEquals(calc.display(), "5");
    }

    @Test(description = "Only one decimal point is allowed")
    public void onlyOneDecimalPointAllowed() {

        calc.enter("1.2.3");

        assertEquals(calc.display(), "1.23");
    }

    @Test(description = "Decimal first gives zero point")
    public void decimalFirstGivesZeroPoint() {

        calc.press("decimal").press("5");

        assertEquals(calc.display(), "0.5");
    }

    @Test(description = "Digit after result starts a new number")
    public void digitAfterResultStartsNewNumber() {

        calc.calculate("2", "add", "3");
        calc.enter("7");

        assertEquals(calc.display(), "7");
    }

    @Test(description = "Operator after result continues from result")
    public void operatorAfterResultContinuesFromResult() {

        calc.calculate("2", "add", "3");
        calc.multiply().enter("4").equals();

        assertEquals(calc.display(), "20");
    }

    @Test(description = "Input is capped at 15 digits")
    public void inputIsCappedAt15Digits() {

        calc.enter("12345678901234567890");

        assertEquals(calc.display(), "123456789012345");
    }

    @Test(description = "Equals without operator does nothing")
    public void equalsWithoutOperatorDoesNothing() {

        calc.enter("42").equals();

        assertEquals(calc.display(), "42");
    }

    // --------------------------------------------------
    // CLEAR AND DELETE
    // --------------------------------------------------

    @Test(description = "Delete removes last digit")
    public void deleteRemovesLastDigit() {

        calc.enter("123").delete();

        assertEquals(calc.display(), "12");
    }

    @Test(description = "Delete on single digit resets to zero")
    public void deleteOnSingleDigitResetsToZero() {

        calc.enter("7").delete();

        assertEquals(calc.display(), "0");
    }

    @Test(description = "Clear resets everything")
    public void clearResetsEverything() {

        calc.enter("8").add().enter("2").clear();

        assertEquals(calc.display(), "0");
        assertEquals(calc.expression(), "");

        calc.enter("3").equals();

        assertEquals(calc.display(), "3");
    }

    // --------------------------------------------------
    // ERROR HANDLING
    // --------------------------------------------------

    @Test(description = "Division by zero shows error")
    public void divisionByZeroShowsError() {

        assertEquals(calc.calculate("5", "divide", "0"), "Error");
    }

    @Test(description = "Error blocks operators")
    public void errorBlocksOperators() {

        calc.calculate("5", "divide", "0");
        calc.add();

        assertEquals(calc.display(), "Error");
    }

    @Test(description = "Digit after error recovers")
    public void digitAfterErrorRecovers() {

        calc.calculate("5", "divide", "0");
        calc.enter("9");

        assertEquals(calc.display(), "9");
    }

    @Test(description = "Clear recovers from error")
    public void clearRecoversFromError() {

        calc.calculate("5", "divide", "0");
        calc.clear();

        assertEquals(calc.display(), "0");
    }

    @Test(description = "Chained division by zero shows error")
    public void chainedDivisionByZeroShowsError() {

        calc.enter("8").divide().enter("0").add();

        assertEquals(calc.display(), "Error");
    }

    // --------------------------------------------------
    // KEYBOARD SUPPORT
    // --------------------------------------------------

    @Test(description = "Typing expression and Enter")
    public void typingExpressionAndEnter() {

        calc.type("12*3").typeEnter();

        assertEquals(calc.display(), "36");
    }

    @Test(description = "Backspace deletes last digit")
    public void backspaceDeletes() {

        calc.type("45").typeBackspace();

        assertEquals(calc.display(), "4");
    }

    @Test(description = "Escape clears calculator")
    public void escapeClears() {

        calc.type("9+1").typeEscape();

        assertEquals(calc.display(), "0");
    }
}
