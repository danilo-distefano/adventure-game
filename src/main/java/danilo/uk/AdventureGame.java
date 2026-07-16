package danilo.uk;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class AdventureGame {

    private final Map<String, Location> adventureMap = new HashMap<>();
    private String currentPlace;


    private enum Compass{
        N("NORTH"),
        S("SOUTH"),
        W("WEST"),
        E("EAST"),
        NE("NORTH EAST"),
        NW("NORTH WEST"),
        SE("SOUTH EAST"),
        SW("SOUTH WEST");

        private final String direction;

        Compass(String direction) {
            this.direction = direction;
        }
    }

    private record Location(String description, Map<Compass, String> nextPlaces){}

    public AdventureGame(String filePath) {
        loadLocations(filePath);
    }

    public String getCurrentPlace() {
        return currentPlace;
    }

    public void setCurrentPlace(String currentPlace) {
        this.currentPlace = currentPlace;
    }

    public void loadLocations(String filePath){

        File file = new File(
                filePath.isEmpty() ? "src/main/java/danilo/uk/AdventureGameLocationData.csv" : filePath);
        Scanner scannerFile = null;
        try {
            scannerFile = new Scanner(file);
            loadLocationsFromFile(scannerFile);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        String lineSep = "-".repeat(40);
        System.out.println(lineSep);
        adventureMap.forEach((k,v) -> System.out.printf("%s:%s%n%n", k,v));
    }

    private void loadLocationsFromFile(Scanner scannerFile){
        while (scannerFile.hasNextLine()){
            String[] row = scannerFile.nextLine().split(",");
            String name = row[0].trim();
            String description = row[1].trim();
            Map<Compass, String> nextPlaces = buildNextPlaces(row);

            String lineSep = "-".repeat(40);
            System.out.println(lineSep);
            System.out.printf("location: %s\n\tdescription -> %s\n", name, description);
            nextPlaces.forEach((k,v) -> System.out.printf(" (%s, %s), ", k, v));
            System.out.println();
            Location location = new Location(description, nextPlaces);
            adventureMap.put(name, location);
        }
    }

    private Map<Compass, String> buildNextPlaces(String[] row) {
        Map<Compass, String> nextPlaces = new HashMap<>();
        for (int i=2; i<row.length; i++){
            try{
                String[] place = row[i].trim().split(":");
                Arrays.asList(place).replaceAll(String::trim);
                Compass direction = Compass.valueOf(place[0]);
                String locationName = place[1];
                nextPlaces.put(direction,locationName);
            } catch (IllegalArgumentException e){
                System.out.println("Not a valid direction");
            }
        }
        return nextPlaces;
    }

    private void visit(Location location){
        String description = location.description;
        Map<Compass, String> nextPlaces = location.nextPlaces;
        System.out.printf("*** You are standing %s ***\n", description);
        StringBuilder possibleDirections = new StringBuilder();
        possibleDirections.append("From here you can move to:\n");
        nextPlaces.forEach(
                (k,v) -> possibleDirections.append("• a %s to the %s (%s)\n".formatted(v, k.direction, k)));
        System.out.println(possibleDirections);
        System.out.println("Select Your Compass (N, S, W, E, NE, NW, SE, SW) or Q to quit >>");
    }

    public void move(String direction) {
        Compass compass=null;
        try {
            compass = Compass.valueOf(direction);
        } catch (IllegalArgumentException e) {
            for(Compass enumValue: Compass.values()) {
                if (enumValue.direction.equals(direction)){
                    compass = enumValue;
                    break;
                }
            }
            if (compass == null){
                System.out.println("Not a valid direction");
                visit(adventureMap.get(currentPlace));
                return;
            }
//            int index = Arrays.asList(Compass.values()).indexOf(direction.toUpperCase());
//            if (index!=-1) {
//                compass = Arrays.asList(Compass.values()).get(index);
//            } else {
//                System.out.println("Not a valid direction");
//                visit(adventureMap.get(currentPlace));
//                return;
//            }
        }

        Map<Compass, String> nextPlaces = adventureMap.get(currentPlace).nextPlaces;
        String moveTo = nextPlaces.get(compass);
        if (moveTo!=null){
            setCurrentPlace(moveTo);
            visit(adventureMap.get(moveTo));
        } else {
            System.out.printf("CHECK THE MAP: Cannot move %s from %s\n", direction, currentPlace);
            visit(adventureMap.get(currentPlace));
        }
    }

    public void play(String location){
        if (adventureMap.containsKey(location)){
            currentPlace = location;
            visit(adventureMap.get(location));
        } else {
            System.out.printf("%s is not a valid location", location);
        }
    }
}