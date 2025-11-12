package com.dsi.aiagent.tools;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTool {

    @Tool("Additionne deux nombres")
    public double add(double a, double b) {
        System.out.println("Tool appelé: Addition de " + a + " + " + b);
        return a + b;
    }

    @Tool("Soustrait deux nombres")
    public double subtract(double a, double b) {
        System.out.println("Tool appelé: Soustraction de " + a + " - " + b);
        return a - b;
    }

    @Tool("Multiplie deux nombres")
    public double multiply(double a, double b) {
        System.out.println("Tool appelé: Multiplication de " + a + " * " + b);
        return a * b;
    }

    @Tool("Divise deux nombres")
    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException("Division par zéro impossible");
        }
        System.out.println("Tool appelé: Division de " + a + " / " + b);
        return a / b;
    }
}