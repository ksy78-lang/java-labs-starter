package edu.course.lab03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PriceCalculatorTest {

    @Test
    public void testNoDiscount() {
        DiscountPolicy policy = new NoDiscount();
        PriceCalculator calculator = new PriceCalculator(policy);
        
        assertEquals(100.0, calculator.calculate(100.0), 0.001);
    }

    @Test
    public void testPercentDiscount() {
        DiscountPolicy policy = new PercentDiscount(20.0);
        PriceCalculator calculator = new PriceCalculator(policy);
        
        assertEquals(80.0, calculator.calculate(100.0), 0.001);
    }

    @Test
    public void testPolicyReplacement() {
        PriceCalculator noDiscountCalc = new PriceCalculator(new NoDiscount());
        assertEquals(200.0, noDiscountCalc.calculate(200.0), 0.001);
        
        PriceCalculator percentCalc = new PriceCalculator(new PercentDiscount(10.0));
        assertEquals(180.0, percentCalc.calculate(200.0), 0.001);
    }

    @Test
    public void testEdgeCases() {
       
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(-5.0));
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(105.0));
        assertThrows(IllegalArgumentException.class, () -> new PriceCalculator(null));
        
        DiscountPolicy policy = new NoDiscount();
        assertThrows(IllegalArgumentException.class, () -> policy.apply(-50.0));
    }
}