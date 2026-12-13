package year2026;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Scanner;
import java.util.Set;

import main.Challenge;

public class Day07Part2 extends Challenge {
    
    private String solve(Map<String, Set<String>> locations) {
        Map<String, Set<String>> opositeWay = new HashMap<>();
        for (Entry<String, Set<String>> locDesc : locations.entrySet()) {
            for (String desc : locDesc.getValue()) {
                if (desc.startsWith("at ")) {
                    continue;
                }
                
                if (desc.startsWith("between ")) {
                    String[] locString = desc.substring("between ".length()).split(" and ");
                    opositeWay.putIfAbsent(locString[0], new HashSet<>());
                    opositeWay.get(locString[0]).add("twice " + locString[1] + " to " + locDesc.getKey());
                    opositeWay.putIfAbsent(locString[1], new HashSet<>());
                    opositeWay.get(locString[1]).add("twice " + locString[0] + " to " + locDesc.getKey());
                }
                else {
                    String[] locAndRef = desc.split(" from ");
                    String[] locString = locAndRef[0].split(",");
                    int symetricX = -Integer.parseInt(locString[0]);
                    int symetricY = -Integer.parseInt(locString[1]);
                    opositeWay.putIfAbsent(locAndRef[1], new HashSet<>());
                    opositeWay.get(locAndRef[1]).add(symetricX + "," + symetricY + " from " + locDesc.getKey());
                }                
            }
        }
        
        for (Entry<String, Set<String>> locDesc : opositeWay.entrySet()) {
            locations.putIfAbsent(locDesc.getKey(), new HashSet<>());
            locations.get(locDesc.getKey()).addAll(locDesc.getValue());
        }
        
        // TODO Coisas que são iguais só muda a key tem de ser duplicadas
        
        int[] loc = solve(locations, "X", new HashMap<>(), new HashSet<>(), 0);
        if (loc == null) {
            throw new IllegalStateException("Could not find a path from X to a location something is missing in the implemention, but that wasn't a problem for my input");
        }
        
        return loc[0] + "," + loc[1];
    }
    
    private int[] solve(Map<String, Set<String>> locations, String target, Map<String, int[]> calculated, Set<String> seen, int depth) {
        if (calculated.containsKey(target)) {
            return calculated.get(target);
        }
        
        if (seen.contains(target)) {
            return null;
        }
        seen.add(target);
        
        int[] loc = null;
//        System.out.println("| ".repeat(depth) + target);
        for (String locationDesc : locations.get(target)) {
//            System.out.println("| ".repeat(depth) + "- " + locationDesc);
            if (locationDesc.startsWith("at ")) {
                String[] locString = locationDesc.substring(3).split(",");
                loc = new int[] { Integer.parseInt(locString[0]), Integer.parseInt(locString[1]) };
            }
            else if (locationDesc.startsWith("between ")) {
                String[] locString = locationDesc.substring("between ".length()).split(" and ");
                int[] locA = solve(locations, locString[0], calculated, seen, depth + 1);
                int[] locB = solve(locations, locString[1], calculated, seen, depth + 1);
                if (locA == null || locB == null) {
                    continue;
                }
                loc = new int[] { (locB[0] + locA[0]) / 2, (locB[1] + locA[1]) / 2 };
            }
            else if (locationDesc.startsWith("twice ")) {
                String[] locString = locationDesc.substring("twice ".length()).split(" to ");
                int[] locA = solve(locations, locString[0], calculated, seen, depth + 1);
                int[] locB = solve(locations, locString[1], calculated, seen, depth + 1);
                if (locA == null || locB == null) {
                    continue;
                }
                loc = new int[] { 2 * locB[0] - locA[0], 2 * locB[1] - locA[1] };
            }
            else {
                String[] locAndRef = locationDesc.split(" from ");
                int[] refLoc = solve(locations, locAndRef[1], calculated, seen, depth + 1);
                if (refLoc == null) {
                    continue;
                }
                String[] locString = locAndRef[0].split(",");
                loc = new int[] { refLoc[0] + Integer.parseInt(locString[0]), refLoc[1] + Integer.parseInt(locString[1]) };
            }
            
            if (loc != null) {
                break;
            }
        }
        
        seen.remove(target);
        
        if (loc != null) {
            calculated.put(target, loc);
        }
        
        return loc;
    }
    
    @Override
    public String solveString() {
        Map<String, Set<String>> locations = new HashMap<>();
        
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            String[] parts = reader.nextLine().split(" is ");
            locations.putIfAbsent(parts[0], new HashSet<>());
            locations.get(parts[0]).add(parts[1]);
        }
        reader.close();
        
        printDependencyGraph();
        return "";
        
//        return solve(locations);
    }

    private void printDependencyGraph() {
        List<String> input = new ArrayList<>();
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            input.add(reader.nextLine());
        }
        reader.close();
        
        String[] replacedLines = replacedInSamePlace(input.toArray(new String[0]));
        for (int i = 0; i < 15; i++) {
            replacedLines = replacedInSamePlace(replacedLines);
        }
        
        Map<String, Set<String>> dependencies = buildDependenciesMap(replacedLines);
        printPathToSucess(dependencies, "X", new HashSet<>(), 0);
    }

    private String[] replacedInSamePlace(String[] input) {
        Map<String, Set<String>> betweenPhrases = new HashMap<>();
        StringBuilder lines = new StringBuilder();
        lines.append("\n");
        Scanner reader = getInputFile();
        for (String line : input) {
            String[] parts = line.split(" is ");
            if (parts[1].startsWith("between ")) {
                putInMap(betweenPhrases, parts[1], parts[0]);
            }
            
            lines.append(line);
            lines.append("\n");
        }        
        reader.close();
        
        List<Set<String>> samePosGroups = new ArrayList<>();
        List<Integer> groupsWithCommon = new ArrayList<>(); 
        for (Set<String> group : betweenPhrases.values()) {
            groupsWithCommon.clear();
            for (int i = 0; i < samePosGroups.size(); i++) {
                if (haveCommonElement(samePosGroups.get(i), group)) {
                    groupsWithCommon.add(i);
                }
            }
            
            if (groupsWithCommon.isEmpty()) {
                samePosGroups.add(group);
            }
            else {
                samePosGroups.get(groupsWithCommon.get(0)).addAll(group);
                for (int i = groupsWithCommon.size() - 1; i >= 1; i++) {
                    samePosGroups.get(groupsWithCommon.get(0)).addAll(samePosGroups.get(groupsWithCommon.get(i)));
                    samePosGroups.remove((int) groupsWithCommon.get(i));
                }
            }
        }
        
        String replaced = lines.toString();
        for (Set<String> group : samePosGroups) {
            String k = group.iterator().next();
            for (String e : group) {
                replaced = replaced.replace(" " + e + " ", " " + k + " ");
                replaced = replaced.replace("\n" + e + " ", "\n" + k + " ");
                replaced = replaced.replace(" " + e + "\n", " " + k + "\n");
            }
        }
        
        return replaced.trim().split("\n");
    }
    
    private boolean haveCommonElement(Set<String> s1, Set<String> s2) {
        for (String e : s1) {
            if (s2.contains(e)) {
                return true;
            }
        }
        
        return false;
    }

    private Map<String, Set<String>> buildDependenciesMap(String[] lines) {
        Map<String, Set<String>> map = new HashMap<>();
        for (String line : lines) {
            String[] parts = line.split(" is ");
            if (parts[1].startsWith("at ")) {
                continue;
            }
            else if (parts[1].startsWith("between ")) {
                String[] locString = parts[1].substring("between ".length()).split(" and ");
                putInMap(map, parts[0], sortedDependency(locString[0], locString[1]));
                putInMap(map, locString[0], sortedDependency(parts[0], locString[1]));
                putInMap(map, locString[1], sortedDependency(parts[0], locString[0]));
            }
            else {
                String ref = parts[1].split(" from ")[1];
                putInMap(map, parts[0], ref);
                putInMap(map, ref, parts[0]);
            }
        }
        
        return map;
    }
    
    private boolean printPathToSucess(Map<String, Set<String>> dependencies, String target, Set<String> seen, int depth) {
        if (!dependencies.containsKey(target)) {
            System.out.println("| ".repeat(depth) + target + " SUCCESS, no dependencies");
            return true;
        }
        
        if (seen.contains(target)) {
            System.out.println("| ".repeat(depth) + target + " PATH FAILED, it was already a dependency");
            return false;
        }
        seen.add(target);
        
        System.out.println("| ".repeat(depth) + target);
        for (String dependency : dependencies.get(target)) {
            if (dependency.contains(" ")) {
                System.out.println("| ".repeat(depth + 1) + "------(" + dependency + ")");
                String[] parts = dependency.split(" ");
                if (printPathToSucess(dependencies, parts[0], seen, depth + 1) && 
                        printPathToSucess(dependencies, parts[1], seen, depth + 1)) {
                    seen.remove(target);
                    return true;
                }
            }
            else if (printPathToSucess(dependencies, dependency, seen, depth + 1)) {
                seen.remove(target);
                return true;
            }
        }
        
        seen.remove(target);
        return false;
    }
    
    private void putInMap(Map<String, Set<String>> map, String key, String value) {
        map.putIfAbsent(key, new HashSet<>());
        map.get(key).add(value);
    }
    
    private String sortedDependency(String s1, String s2) {
        String[] sorted = new String[] { s1, s2 };
        Arrays.sort(sorted);
        return String.join(" ", sorted);
    }

    @Override
    public long solve() {
        // Ignore
        return 0;
    }

}
