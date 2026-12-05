package year2026;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import main.Challenge;

public class Day05Part2 extends Challenge {
    
    private long solve(List<String> ops) {
        Set<Integer> possibles = new HashSet<>();
        Set<Integer> current = new HashSet<>();
        current.add(0);
        while (true) {
            Set<Integer> buttonClicked = new HashSet<>();
            for (String op : ops) {
                for (int baseValue : current) {
                    buttonClicked.add(applyOpWithGuard(baseValue, op));
                }
            }
            
            if (current.equals(buttonClicked)) {
                break;
            }
            possibles.addAll(buttonClicked);
            current = buttonClicked;
        }
        
        long sum = 0;
        for (int possible : possibles) {
            sum += possible;
        }
        
        return sum;
    }
    
    private int applyOpWithGuard(int value, String op) {
        long applyOpResult = applyOp(value, op);
        if (applyOpResult > 9999) {
            return value;
        }
        
        return (int) applyOpResult;
    }
    
    private long applyOp(long value, String op) {
        if (op.startsWith("*")) {
            return value * Integer.parseInt(op.substring(1));
        }
        
        if (op.startsWith("/")) {
            return value / Integer.parseInt(op.substring(1));
        }
        
        if (op.equals("oct")) {
            return toOct(value);
        }
        
        if (op.equals("bksp")) {
            return value / 10;
        }
        
        if (op.contains("->")) {
            String[] replacement = op.split("->");
            String newValue = Long.toString(value).replace(replacement[0], replacement[1]);
            return Long.parseLong(newValue);
        }
        
        return value == 0 ? Long.parseLong(op) : Long.parseLong(value + op);
    }
    
    private int toOct(long baseTen) {
        int pow = 0;
        while (Math.pow(8, pow) <= baseTen) {
            pow++;
        }
        pow--;
        
        int baseEight = 0;
        while (pow >= 0) {
            baseEight *= 10;
            baseEight += baseTen / Math.pow(8, pow);
            baseTen %= Math.pow(8, pow);
            pow--;
        }
        
        return baseEight;
    }
    
    @Override
    public long solve() {
        List<String> ops = new ArrayList<>();
        
        Scanner reader = getInputFile();
        for (String op : reader.nextLine().split(" ")) {
            ops.add(op.substring(1, op.length() - 1));
        }
        reader.close();
        
        return solve(ops);
    }

}
