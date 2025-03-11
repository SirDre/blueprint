package test.violations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import main.violations.RuleViolation;
import main.violations.ViolationList;

public class ViolationListTests {
    @Nested
    class ConstructorTests {
        @Test
        public void empty_arg_constructor() {
            // Given a list constructed with the no-arg constructor
            ViolationList list = new ViolationList();

            // (No When)

            // Then the list has no violations present
            assertFalse(list.hasViolations());
        }

        @Test
        public void copy_constructor_of_empty_list() {
            // Given a list with no violations
            ViolationList originalList = new ViolationList();

            // When a copy of the list is made
            ViolationList copyOfList = new ViolationList(originalList);

            // Then the copy has no violations present
            assertFalse(copyOfList.hasViolations());
        }

        @Test
        public void copy_constructor_of_non_empty_list() {
            // Given a list with violations
            ViolationList originalList = new ViolationList();
            originalList.add(RuleViolation.STACK_OVERLARGE);

            // When a copy of the list is made
            ViolationList copyOfList = new ViolationList(originalList);

            // Then the copy has violations present
            assertTrue(copyOfList.hasViolations());
        }
    }

    @Nested
    class AddingAndToStringTests {
        @Test
        public void an_empty_list_returns_NONE() {
            // Given a list with no violations
            ViolationList emptyList = new ViolationList();

            // When the toString is called
            String actualValue = emptyList.toString();

            // Then the result is NONE
            assertEquals("NONE", actualValue);
        }

        @ParameterizedTest
        @CsvSource({
                "DESCENDING_DICE",
                "BUILDING_OVERLARGE",
                "STACK_OVERLARGE",
                "INVALID_PLACEMENT"
        })
        public void a_list_with_one_violation_returns_that_violation(String violationText) {
            // Given a list with one violation
            ViolationList list = new ViolationList();
            list.add(RuleViolation.valueOf(violationText));

            // When the toString is called
            String actualValue = list.toString();

            // Then the result is the violation text in square brackets
            String expectedValue = String.format("[%s]", violationText);
            assertEquals(expectedValue, actualValue);
        }

        @ParameterizedTest
        @CsvSource({
                "DESCENDING_DICE",
                "BUILDING_OVERLARGE",
                "STACK_OVERLARGE",
                "INVALID_PLACEMENT"
        })
        public void a_list_with_one_violation_added_twice_returns_one_violation(String violationText) {
            // Given a list where the same violation is added twice
            ViolationList list = new ViolationList();
            list.add(RuleViolation.valueOf(violationText));
            list.add(RuleViolation.valueOf(violationText));

            // When the toString is called
            String actualValue = list.toString();

            // Then the result is the violation text in square brackets
            String expectedValue = String.format("[%s]", violationText);
            assertEquals(expectedValue, actualValue);
        }

        @ParameterizedTest
        @CsvSource({
                "DESCENDING_DICE,BUILDING_OVERLARGE,STACK_OVERLARGE,INVALID_PLACEMENT",
                "BUILDING_OVERLARGE,DESCENDING_DICE,STACK_OVERLARGE,INVALID_PLACEMENT",
                "STACK_OVERLARGE,INVALID_PLACEMENT,DESCENDING_DICE,BUILDING_OVERLARGE",
                "BUILDING_OVERLARGE,DESCENDING_DICE,STACK_OVERLARGE,INVALID_PLACEMENT"
        })
        public void a_list_with_violations_added_out_of_order_returns_violations_in_order(String violationTextOne,
                String violationTextTwo, String violationTextThree, String violationTextFour) {
            // Given a list where violations are added out of order
            ViolationList list = new ViolationList();
            list.add(RuleViolation.valueOf(violationTextOne));
            list.add(RuleViolation.valueOf(violationTextTwo));
            list.add(RuleViolation.valueOf(violationTextThree));
            list.add(RuleViolation.valueOf(violationTextFour));

            // When the toString is called
            String actualValue = list.toString();

            // Then the result is the violation text in square brackets
            String expectedValue = "[BUILDING_OVERLARGE, DESCENDING_DICE, INVALID_PLACEMENT, STACK_OVERLARGE]";
            assertEquals(expectedValue, actualValue);
        }
    }

}
