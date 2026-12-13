package year2026;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import main.Challenge;

public class Day11Part1 extends Challenge {
    
    private abstract class Instruction {
        
        private Condition condition;
        public long value;
        
        public Instruction(long value, Condition condition) {
            this.condition = condition;
            this.value = value;
        }
        
        public long runIfMeetCondition(long acc) {
            if (condition == null || condition.isMet(acc)) {
                return execute(acc);
            }
            
            return acc;
        }
        
        public abstract long execute(long acc);
        
        @SuppressWarnings("unused")
        public String string() {
            return condition == null ? toString() : toString() + " if " + condition.toString();
        }
        
    }
    
    private interface Condition {
        
        boolean isMet(long acc);
        
    }
    
    
    private class SumInstruction extends Instruction {
        
        public SumInstruction(long value, Condition condition) {
            super(value, condition);
        }
        
        @Override
        public long execute(long acc) {
            return acc + value;
        }
        
        @Override
        public String toString() {
            return "acc = acc + " + value;
        }   
        
    }
    
    private class SubtractionInstruction extends Instruction {
        
        public SubtractionInstruction(long value, Condition condition) {
            super(value, condition);
        }
        
        @Override
        public long execute(long acc) {
            return value - acc;
        }
        
        @Override
        public String toString() {
            return "acc = " + value + " - acc";
        }       
        
    }
    
    private class GreaterThanCondition implements Condition {
        
        private long value;
        
        public GreaterThanCondition(long value) {
            this.value = value;
        }
        
        @Override
        public boolean isMet(long acc) {
            return acc > value;
        }
        
        @Override
        public String toString() {
            return "acc > " + value;
        }       
    }
    
    
    private class LowerThanCondition implements Condition {
        
        private long value;
        
        public LowerThanCondition(long value) {
            this.value = value;
        }
        
        @Override
        public boolean isMet(long acc) {
            return acc < value;
        }
        
        @Override
        public String toString() {
            return "acc < " + value;
        }       
        
    }
    
    
    private long solve(List<Instruction> instructions, int initialAcc) {
        long acc = initialAcc;
        for (Instruction instruction : instructions) {
            acc = instruction.runIfMeetCondition(acc);
        }
        
        return acc;
    }
    
    @Override
    public long solve() {
        List<Instruction> instructions = new ArrayList<>();
        
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            String line = reader.nextLine();
            String instructionPart = line;
            Condition condition = null;
            if (line.contains(" if ")) {
                String[] parts = line.split(" if ");
                instructionPart = parts[0];
                
                if (parts[1].contains(">")) {
                    long value = Long.parseLong(parts[1].substring("acc > ".length()));
                    condition = new GreaterThanCondition(value);
                }
                else {
                    long value = Long.parseLong(parts[1].substring("acc < ".length()));
                    condition = new LowerThanCondition(value);
                }
            }
            
            Instruction instruction;
            if (instructionPart.contains("+")) {
                long value = Long.parseLong(instructionPart.substring("acc = acc + ".length()));
                instruction = new SumInstruction(value, condition);
            }
            else {
                int prefix = "acc = ".length();
                int suffix = instructionPart.length() - " - acc".length();
                long value = Long.parseLong(instructionPart.substring(prefix, suffix));
                instruction = new SubtractionInstruction(value, condition);
            }
            
            instructions.add(instruction);
        }
        reader.close();
        
        int initAcc = 2026;
        return solve(instructions, initAcc);
    }

}
