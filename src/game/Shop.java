package game;

import model.characters.Character;
import model.exceptions.InvalidActionException;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {
    
    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי
    
    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }
    
    // ============================================================
    // ניהול מלאי החנות
    // ============================================================
    
    /**
     * מוסיף פריט לחנות עם כמות מסוימת.
     * 
     * @param item הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {
        if (inventory.contains(item)) {
            int stock = this.stock.remove(item.getName());
            this.stock.put(item.getName(),stock + quantity);
            return;
        }

        this.inventory.add(item);
        this.stock.put(item.getName(),quantity);
    }
    
    /**
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     * 
     * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> list = new ArrayList<>();
        for (Item item : this.inventory) {
            if (this.stock.get(item.getName()) > 0) {
                list.add(item);
            }
        }

        return list;
    }
    
    /**
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     * 
     * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> list = new ArrayList<>();
        switch (category) {
            case "weapon" -> {
                for (Item item : inventory) {
                    if (item instanceof Weapon) {
                        list.add(item);
                    }
                }
            }
            case "armor" -> {
                for (Item item : inventory) {
                    if (item instanceof Armor) {
                        list.add(item);
                    }
                }
            }
            case "potion" -> {
                for (Item item : inventory) {
                    if (item instanceof Potion) {
                        list.add(item);
                    }
                }
            }
        }

        return list;
    }
    
    // ============================================================
    // קנייה ומכירה
    // ============================================================
    
    /**
     * מימוש buyItem
     * השחקן קונה פריט מהחנות.
     * 
     * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName) 
            throws ItemNotFoundException, InsufficientGoldException, 
                   InventoryFullException {

        if (this.stock.get(itemName) == null || this.stock.get(itemName) == 0) {
            throw new ItemNotFoundException(itemName);
        }
        if (customer.getMaxInventorySize() == customer.getInventorySize()) {
            throw new InventoryFullException(itemName, customer.getMaxInventorySize());
        }

        Item wantedItem = null;
        for (Item item : this.inventory) {
            if (itemName.equals(item.getName())) {
                wantedItem = item;
                break;
            }
        }

        if (!customer.spendGold(wantedItem.getBuyPrice())) {
            throw new InsufficientGoldException(wantedItem.getBuyPrice(), customer.getGold());
        }

        customer.addItem(wantedItem);
        int num = stock.get(itemName);
        stock.remove(itemName);
        stock.put(itemName, num - 1);

        return wantedItem;
    }
    
    /**
     * השחקן מוכר פריט לחנות.
     * 
     * @param seller השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException אם הפריט לא נמצא במלאי השחקן
     */
    public int sellItem(Character seller, String itemName) 
            throws ItemNotFoundException {

        Item selling = seller.removeItem(itemName);

        if (!selling.isSellable()) {
            // Return item to seller and throw
            try {
                seller.addItem(selling);
            } catch (InventoryFullException e) {
                // Should not happen
            }
            throw new ItemNotFoundException(itemName);
        }


        int sellPrice = selling.getSellPrice();
        seller.addGold(sellPrice);
        addItemToShop(selling, 1);

        return sellPrice;
    }
    
    /**
     * מחזיר את כמות המלאי של פריט מסוים.
     * 
     * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        return stock.getOrDefault(itemName, 0);
    }
    
    /**
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     * 
     * @return הערך הכולל
     */
    public int getTotalValue() {
        int total = 0;
        for (Item item : inventory) {
            int quantity = stock.getOrDefault(item.getName(), 0);
            total += item.getBuyPrice() * quantity;
        }
        return total;
    }
    
    // ============================================================
    // דוחות (שימוש ב-HashMap)
    // ============================================================
    
    /**
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     * 
     * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> map = new HashMap<>();
        for (Item item : this.inventory) {
            map.put(item.getName(),"Price: " + item.getBuyPrice() +
                    ", Stock: " + this.stock.get(item.getName()));
        }
        return map;
    }
    
    /**
     * משווה מחירים בין קנייה למכירה.
     * 
     * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> map = new HashMap<>();
        for (Item item : this.inventory) {
            int[] arr= {item.getBuyPrice(),item.getSellPrice()};
            map.put(item.getName(),arr);
        }
        return map;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getUniqueItemCount() {
        return inventory.size();
    }
    
    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
            name, getUniqueItemCount(), getTotalItemCount());
    }
}
