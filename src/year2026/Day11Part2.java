package year2026;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import main.Challenge;

public class Day11Part2 extends Challenge {
    
    private abstract class Instruction {
        
        private Condition condition;
        public long value;
        
        public Instruction(long value, Condition condition) {
            this.condition = condition;
            this.value = value;
        }
        
        public List<Long> possibleInputsOnRevert(long result) {
            List<Long> inputs = new ArrayList<>();
            if (condition != null && !condition.isMet(result)) {
                inputs.add(result);
            }
            
            long revert = revert(result);
            if (condition == null || condition.isMet(revert)) {
                inputs.add(revert);
            }
            
            return inputs;
        }

        public List<long[]> possibleInputsOnRevert(long[] result) {
            List<long[]> inputs = new ArrayList<>();
            if (condition != null) {
                long[] nonMeeting = condition.filterIntervalNotMeeting(result);
                if (nonMeeting != null) {
                    inputs.add(nonMeeting);
                }
            }
            
            long[] reverted = revert(result);
            if (condition == null || (condition.isMet(reverted[0]) && condition.isMet(reverted[1]))) {
                inputs.add(reverted);
            }
            else {
                long[] meeting = condition.filterIntervalMeeting(reverted);
                if (meeting != null) {
                    inputs.add(meeting);
                }
            }
            
            return inputs;
        }
        
        public abstract long execute(long acc);
        
        public abstract long revert(long result);
        
        public abstract long[] revert(long[] result);
        
        @SuppressWarnings("unused")
        public String string() {
            return condition == null ? toString() : toString() + " if " + condition.toString();
        }
        
    }
    
    private interface Condition {
        
        boolean isMet(long acc);
        
        long[] filterIntervalNotMeeting(long[] interval);
        
        long[] filterIntervalMeeting(long[] interval);
        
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
        public long revert(long result) {
            return result - value;
        }
        
        @Override
        public long[] revert(long[] result) {
            return new long[] { revert(result[0]), revert(result[1]) };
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
        public long revert(long result) {
            return value - result;
        }
        
        @Override
        public long[] revert(long[] result) {
            return new long[] { revert(result[1]), revert(result[0])};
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
        public long[] filterIntervalNotMeeting(long[] interval) {
            return interval[1] <= value ? interval : interval[0] > value ? null : new long[] { interval[0] , value };
        }
        
        @Override
        public long[] filterIntervalMeeting(long[] interval) {
            return interval[0] > value ? interval : interval[1] <= value ? null : new long[] { value + 1 , interval[1] };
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
        public long[] filterIntervalNotMeeting(long[] interval) {
            return interval[0] >= value ? interval : interval[1] < value ? null : new long[] { value, interval[1] };
        }
        
        @Override
        public long[] filterIntervalMeeting(long[] interval) {
            return interval[1] < value ? interval : interval[0] >= value ? null : new long[] { interval[0], value - 1 };
        }
        
        @Override
        public String toString() {
            return "acc < " + value;
        }       
        
    }
    
    private long solve(List<Instruction> instructions, long initialAcc) {
        List<long[]> results = new ArrayList<>();
        results.add(new long[] { initialAcc, initialAcc });
        Set<long[]> possibleInputs = new HashSet<>();
        for (int i = instructions.size() - 1; i >= 0; i--) {
            possibleInputs.clear();
//            System.out.println("it is on instruction " + i + " and it has to process " + count(results) + " inputs: " /*+ toString(results)*/);
            for (long[] result : results) {
                possibleInputs.addAll(instructions.get(i).possibleInputsOnRevert(result));
            }
            results.clear();
            results.addAll(possibleInputs);
            joinIntervals(results);
        }
        
//        System.out.println("ended with " + results.size() + " inputs: " + toString(results));
        
        return count(results);
    }
    
    @SuppressWarnings("unused")
    private long solveBruteForce(List<Instruction> instructions, long initialAcc) {
        Set<Long> results = new HashSet<>();
        results.add(initialAcc);
        Set<Long> possibleInputs = new HashSet<>();
        for (int i = instructions.size() - 1; i >= 0; i--) {
            possibleInputs.clear();
//            System.out.println("it is on instruction " + i + " and it has to process " + results.size() + " inputs: " /*+ results*/);
//            if (i == 150) {
//                throw new IllegalAccessError();
//            }
            for (long result : results) {
                possibleInputs.addAll(instructions.get(i).possibleInputsOnRevert(result));
            }
            results.clear();
            results.addAll(possibleInputs);
        }
        
//        System.out.println("ended with " + results.size() + " inputs: " + results);
        
        return results.size();
    }
    
    private void joinIntervals(List<long[]> intervals) {
        Collections.sort(intervals, (a,b) -> a[0] != b[0] ? (a[0] > b[0] ? 1 : -1) : a[1] > b[1] ? 1 : a[1] == b[1] ? 0 : -1);
        
        long last = intervals.get(0)[1];
        for (int i = 1; i < intervals.size(); i++) {
            if (intervals.get(i)[0] - 1 <= last) {
                intervals.get(i - 1)[1] = Math.max(intervals.get(i - 1)[1], intervals.get(i)[1]);
                intervals.remove(i);
                last = intervals.get(i - 1)[1];
                i--;
            }
            else {
                last = intervals.get(i)[1];
            }
        }
    }
    
    private long count(List<long[]> intervals) {
        long count = 0;
        for (long[] interval : intervals) {
            count += interval[1] - interval[0] + 1;
        }
        
        return count;
    }
    
    @SuppressWarnings("unused")
    private String toString(List<long[]> results) {
        StringBuilder sb = new StringBuilder();
        for (long[] res : results) {
            sb.append("[" + res[0] + ", " + res[1] + "], ");
        }
        return "[" + sb.toString() + "]";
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
