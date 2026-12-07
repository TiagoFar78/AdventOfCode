package year2026;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import main.Challenge;

public class Day07Part1 extends Challenge {
    
    private String solve(Map<String, String> locations) {
        int[] loc = solve(locations, "SHOVEL", new HashMap<>());
        return loc[0] + "," + loc[1];
    }
    
    private int[] solve(Map<String, String> locations, String target, Map<String, int[]> seen) {
        if (seen.containsKey(target)) {
            return seen.get(target);
        }
        
        int[] loc = new int[2];
        String locationDesc = locations.get(target);
        if (locationDesc.startsWith("at ")) {
            String[] locString = locationDesc.substring(3).split(",");
            loc[0] = Integer.parseInt(locString[0]);
            loc[1] = Integer.parseInt(locString[1]);
        }
        else if (locationDesc.startsWith("between ")) {
            String[] locString = locationDesc.substring("between ".length()).split(" and ");
            int[] locA = solve(locations, locString[0], seen);
            int[] locB = solve(locations, locString[1], seen);
            loc[0] = (locB[0] + locA[0]) / 2;
            loc[1] = (locB[1] + locA[1]) / 2;
        }
        else {
            String[] locAndRef = locationDesc.split(" from ");
            int[] refLoc = solve(locations, locAndRef[1], seen);
            String[] locString = locAndRef[0].split(",");
            loc[0] = refLoc[0] + Integer.parseInt(locString[0]);
            loc[1] = refLoc[1] + Integer.parseInt(locString[1]);
            
        }
        
        seen.put(target, loc);
        return loc;
    }
    
    @Override
    public String solveString() {
        Map<String, String> locations = new HashMap<>();
        
        Scanner reader = getInputFile();
        while (reader.hasNextLine()) {
            String[] parts = reader.nextLine().split(" is ");
            locations.put(parts[0], parts[1]);
        }
        reader.close();
        
        return solve(locations);
    }

    @Override
    public long solve() {
        // Ignore
        return 0;
    }

}
