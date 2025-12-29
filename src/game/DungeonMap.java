package game;

import model.exceptions.InvalidActionException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת את מפת המבוך.
 * משתמשת ב-HashMap למיפוי מזהי מיקום לאובייקטי GameLocation.
 */
public class DungeonMap {
    
    // HashMap ממזהה מיקום לאובייקט המיקום
    private HashMap<String, GameLocation> locations;
    private String currentLocationId;
    private String startLocationId;
    private String bossLocationId;
    
    public DungeonMap() {
        this.locations = new HashMap<>();
        this.currentLocationId = null;
        this.startLocationId = null;
        this.bossLocationId = null;
    }
    
    // ============================================================
    // ניהול מפה
    // ============================================================
    
    /**
     * מוסיף מיקום חדש למפה.
     * אם זה המיקום הראשון, מגדיר אותו כנקודת ההתחלה.
     * 
     * @param location המיקום להוספה
     */
    public void addLocation(GameLocation location) {
        locations.put(location.getId(),location);
        if (startLocationId == null){
            setStartLocation(location.getId());
        }
    }
    
    /**
     * מחבר שני מיקומים זה לזה (דו-כיווני).
     * 
     * @param locationId1 מזהה מיקום ראשון
     * @param locationId2 מזהה מיקום שני
     * @throws InvalidActionException אם אחד המיקומים לא קיים
     */
    public void connectLocations(String locationId1, String locationId2) 
            throws InvalidActionException {
        if (!locations.containsKey(locationId1)) {
            throw new InvalidActionException("location id doesnt exist in the map", locationId1);
        }
        if (!locations.containsKey(locationId2)) {
            throw new InvalidActionException("location id doesnt exist in the map", locationId2);
        }

        locations.get(locationId1).addConnection(locationId2);
        locations.get(locationId2).addConnection(locationId1);
    }
    
    /**
     * מחזיר מיקום לפי מזהה.
     * 
     * @param locationId מזהה המיקום
     * @return המיקום, או null אם לא קיים
     */
    public GameLocation getLocation(String locationId) {
        if (locations.containsKey(locationId)){
            return locations.get(locationId);
        }
        return null;
    }
    
    /**
     * מחזיר את המיקום הנוכחי.
     * 
     * @return המיקום הנוכחי
     */
    public GameLocation getCurrentLocation() {
        return locations.get(this.currentLocationId);
    }
    
    /**
     * מזיז את השחקן למיקום אחר.
     * ניתן לזוז רק למיקום מחובר!
     * 
     * @param locationId מזהה המיקום החדש
     * @throws InvalidActionException אם המיקום לא קיים או לא מחובר
     */
    public void moveTo(String locationId) throws InvalidActionException {
        if (!locations.containsKey(locationId)){
            throw new InvalidActionException("location doesnt exist",
                    "tried to go to a location that does not exist" + locationId);
        }
        if (!locations.get(this.currentLocationId).isConnectedTo(locationId)){
            throw new InvalidActionException("location does not connect","tried to go from location "
                    + this.currentLocationId +" to that it doesnt connect to " + locationId);
        }

        this.currentLocationId = locationId;
        locations.get(this.currentLocationId).markAsVisited();
    }
    
    /**
     * מחזיר רשימה של כל המיקומים שניתן להגיע אליהם מהמיקום הנוכחי.
     * 
     * @return רשימת מיקומים נגישים
     */
    public ArrayList<GameLocation> getAccessibleLocations() {
        ArrayList<GameLocation> connections = new ArrayList<>();
        GameLocation curr = locations.get(this.currentLocationId);
        if (curr == null){
            return connections;
        }

        for (String connectedLocationId : curr.getConnectedLocationIds()) {
            GameLocation gameLocation= locations.get(connectedLocationId);

            if (gameLocation != null){
                connections.add(gameLocation);
            }
        }
        return connections;
    }
    
    /**
     * מחזיר רשימה של כל המיקומים שכבר ביקרנו בהם.
     * 
     * @return רשימת מיקומים מבוקרים
     */
    public ArrayList<GameLocation> getVisitedLocations() {
        ArrayList<GameLocation> visit = new ArrayList<>();

        for (GameLocation value : locations.values()) {
            if (value.isVisited()){
                visit.add(value);
            }
        }

        return visit;
    }
    
    /**
     * מחזיר רשימה של כל המיקומים שעוד לא ביקרנו בהם.
     * 
     * @return רשימת מיקומים לא מבוקרים
     */
    public ArrayList<GameLocation> getUnvisitedLocations() {
        ArrayList<GameLocation> notVisit = new ArrayList<>();

        for (GameLocation value : locations.values()) {
            if (!value.isVisited()){
                notVisit.add(value);
            }
        }

        return notVisit;
    }
    
    /**
     * מחזיר HashMap שממפה רמת סכנה לרשימת מיקומים.
     * 
     * @return HashMap של (Integer -> ArrayList של GameLocation)
     */
    public HashMap<Integer, ArrayList<GameLocation>> getLocationsByDangerLevel() {
        HashMap<Integer, ArrayList<GameLocation>> dangerLevelMap = new HashMap<>();
        for (GameLocation value : locations.values()) {
            if(dangerLevelMap.containsKey(value.getDangerLevel())){
                dangerLevelMap.put(value.getDangerLevel(),new ArrayList<>());
            }
            dangerLevelMap.get(value.getDangerLevel()).add(value);
        }
        return dangerLevelMap;
    }
    
    /**
     * מחזיר את אחוז ההתקדמות בחקירת המפה.
     * 
     * @return אחוז בין 0.0 ל-1.0
     */
    public double getExplorationProgress() {
        int visitedLocations = getVisitedLocations().size();
        int totalLocations = locations.size();
        return (double) (visitedLocations)/ totalLocations;
    }
    
    // Setters for special locations
    public void setStartLocation(String locationId) {
        this.startLocationId = locationId;
        this.currentLocationId = locationId;
        if (locations.containsKey(locationId)) {
            locations.get(locationId).markAsVisited();
        }
    }
    
    public void setBossLocation(String locationId) {
        this.bossLocationId = locationId;
        if (locations.containsKey(locationId)) {
            locations.get(locationId).setHasMaster(true);
        }
    }
    
    // Getters
    public String getCurrentLocationId() {
        return currentLocationId;
    }
    
    public String getStartLocationId() {
        return startLocationId;
    }
    
    public String getBossLocationId() {
        return bossLocationId;
    }
    
    public int getTotalLocations() {
        return locations.size();
    }
    
    public HashMap<String, GameLocation> getAllLocations() {
        return new HashMap<>(locations);
    }
}
