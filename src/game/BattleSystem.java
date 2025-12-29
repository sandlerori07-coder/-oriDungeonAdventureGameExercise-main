package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Comparator;

/**
 * מערכת הקרב של המשחק.
 * משתמשת ב-Queue לניהול תור הפעולות.
 */
public class BattleSystem {
    
    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;


    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;
        
        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }
    
    // ============================================================
    // ניהול תור פעולות (Queue Management)
    // ============================================================
    
    /**
     * מוסיף פעולה לתור הפעולות.
     * 
     * @param action הפעולה להוספה
     * @throws InvalidActionException אם הקרב כבר הסתיים
     */
    public void queueAction(BattleAction action) throws InvalidActionException {
        if (battleEnded){
            throw new InvalidActionException("queueAction", "battle ended");
        }

        actionQueue.add(action);
    }
    
    /**
     * יוצר ומוסיף פעולה של השחקן.
     * 
     * @param actionType סוג הפעולה
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerAction(BattleAction.ActionType actionType) 
            throws InvalidActionException {
        BattleAction playerAction = new BattleAction(player,enemy,actionType);
        queueAction(playerAction);
    }
    
    /**
     * יוצר ומוסיף פעולה של שימוש בפריט.
     * 
     * @param itemName שם הפריט
     * @throws InvalidActionException אם הקרב הסתיים
     */
    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        BattleAction playerAction = new BattleAction(player,enemy,
                BattleAction.ActionType.USE_ITEM,itemName);
        queueAction(playerAction);
    }
    
    /**
     * יוצר פעולה אקראית לאויב (AI פשוט).
     * - 60% התקפה רגילה
     * - 25% יכולת מיוחדת
     * - 15% הגנה
     * 
     * @return פעולת האויב
     */
    public BattleAction generateEnemyAction() {
        double randomAction = Math.random();
        if(randomAction < 0.6){
            return new BattleAction(enemy,player, BattleAction.ActionType.ATTACK);
        }
        else if (randomAction < 0.85){
            return new BattleAction(enemy,player, BattleAction.ActionType.SPECIAL);
        }
        else {
            return new BattleAction(enemy,player, BattleAction.ActionType.DEFEND);
        }
    }
    
    /**
     * מבצע את הפעולה הבאה בתור.
     * 
     * @return תיאור מה קרה, או null אם התור ריק
     */
    public String processNextAction() {
        if (actionQueue.isEmpty()) {
            return null;
        }

        BattleAction action = actionQueue.remove();
        Character actor = action.getActor();
        Character target = action.getTarget();
        String happened = "";

        switch (action.getActionType()) {
            case FLEE:
                if (executeFlee(actor)){
                    happened = actor.getName() + " fled successfully";
                    this.battleEnded = true;
                }
                else {
                    happened = actor.getName() + " tried to flee";
                }

                break;
            case DEFEND:
                executeDefend(actor);
                happened = actor.getName() + " used Defend";

            break;
            case USE_ITEM:
                try {
                    if (executeUseItem(actor,action.getItemName())){
                        happened = actor.getName() + " used item: "  + action.getItemName();
                    }
                    else{
                     happened = actor.getName() + " item is depleted: " + action.getItemName();
                    }
                } catch (ItemNotFoundException e) {
                    happened = actor.getName() + " couldn't find item: " +action.getItemName();
                }

                break;
            case SPECIAL:
                if (executeSpecialAbility(actor,target)){
                    happened = actor.getName() + " used special ability on " + target.getName();
                }
                else {
                    happened = actor.getName() + " failed to use special ability on " + target.getName();
                }

                break;
            case ATTACK:
                happened = actor.getName() + " attacked " + target.getName() +
                        " with damage number " + executeAttack(actor,target);

                break;
        }

        checkBattleEnd();
        logMessage(happened);
        return happened;
    }
    
    /**
     * מבצע את כל הפעולות בתור עד שהוא מתרוקן או שהקרב נגמר.
     * 
     * @return רשימה של כל התיאורים של מה שקרה
     */
    public ArrayList<String> processAllActions() {
        ArrayList<String> actions = new ArrayList<>();

        while (!actionQueue.isEmpty() && !this.battleEnded){
            String result = processNextAction();
            if (result != null) {
                actions.add(result);
            }
        }
        return actions;
    }
    
    // ============================================================
    // ביצוע פעולות (Action Execution)
    // ============================================================
    
    /**
     * מבצע התקפה רגילה.
     * 
     * @param attacker התוקף
     * @param defender המותקף
     * @return הנזק שנגרם
     */
    private int executeAttack(Character attacker, Character defender) {
        int attackDamage = attacker.calculateAttackDamage();
        defender.takeDamage(attackDamage);
        return attackDamage;
    }
    
    /**
     * מבצע יכולת מיוחדת.
     * 
     * @param actor המבצע
     * @param target היעד
     * @return true אם הצליח
     */
    private boolean executeSpecialAbility(Character actor, Character target) {
        return actor.useSpecialAbility(target);
    }
    
    /**
     * משתמש בפריט.
     * 
     * @param actor המשתמש
     * @param itemName שם הפריט
     * @return true אם הצליח
     * @throws ItemNotFoundException אם הפריט לא נמצא
     */
    private boolean executeUseItem(Character actor, String itemName) 
            throws ItemNotFoundException {
        for (Item item : actor.getInventory()) {
            if (item.getName().equals(itemName))
                if(item instanceof Potion) {
                    if (((Potion) item).use(actor)){
                        actor.pushRecentlyUsed(item);
                        return true;
                    }
                return false;
            }
        }

    throw new ItemNotFoundException(itemName);
    }
    
    /**
     * מבצע פעולת הגנה - מפחית נזק בתור הבא ב-50%.
     * 
     * @param defender המגן
     */
    private void executeDefend(Character defender) {
        logMessage(defender.getName() + " defending");
    }
    
    /**
     * מנסה לברוח מהקרב.
     * סיכוי הצלחה = 30% + (רמת שחקן - רמת אויב) * 5%
     * 
     * @param fleeing הבורח
     * @return true אם ההבריחה הצליחה
     */
    private boolean executeFlee(Character fleeing) {
        Character otherChar = (fleeing == player) ? enemy : player;
        double fleeingChance = (0.05 * ( fleeing.getLevel() - otherChar.getLevel())) + 0.3;
        return Math.random() < fleeingChance;

    }
    
    // ============================================================
    // בדיקת סיום קרב
    // ============================================================
    
    /**
     * בודק אם הקרב הסתיים וקובע מנצח.
     */
    private void checkBattleEnd() {
        if (player.isAlive() && enemy.isAlive()){
            return;
        }
        if (player.isAlive()){
            battleEnded = true;
            this.winner = player;
            this.logMessage(this.player.getName() + " has won");
        }
        else {
            battleEnded = true;
            this.winner = enemy;
            this.logMessage(this.enemy.getName() + "has won");
        }
    }
    
    // ============================================================
    // מיון פעולות לפי עדיפות (שימוש במחלקה אנונימית)
    // ============================================================
    
    /**
     *  מימוש sortActionsByPriority
     * ממיין רשימת פעולות לפי עדיפות (גבוה לנמוך).
     * השתמש ב-Comparator כמחלקה אנונימית!
     * 
     * @param actions רשימת הפעולות למיון
     */
    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        actions.sort((a1, a2) -> Integer.compare(a2.getPriority(), a1.getPriority()));
    }
    
    /**
     *   מימוש getActionsFilteredBy
     * מסנן פעולות לפי תנאי מסוים.
     * השתמש בממשק פונקציונלי!
     * 
     * @param actions רשימת הפעולות
     * @param filter הפילטר (ממשק עם מתודת test)
     * @return רשימה מסוננת
     */
    public ArrayList<BattleAction> getActionsFilteredBy(
            ArrayList<BattleAction> actions, ActionFilter filter) {
        ArrayList<BattleAction> list = new ArrayList<>();
        for (BattleAction action : actions) {
            if (filter.test(action)){
                list.add(action);
            }
        }

        return list;
    }
    
    /**
     * ממשק פונקציונלי לסינון פעולות.
     */
    public interface ActionFilter {
        boolean test(BattleAction action);
    }
    
    // ============================================================
    // Utility Methods
    // ============================================================
    
    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println(message);
    }
    
    // Getters
    public Character getPlayer() {
        return player;
    }
    
    public Character getEnemy() {
        return enemy;
    }
    
    public boolean isBattleEnded() {
        return battleEnded;
    }
    
    public Character getWinner() {
        return winner;
    }
    
    public ArrayList<String> getBattleLog() {
        return new ArrayList<>(battleLog);
    }
    
    public int getQueueSize() {
        return actionQueue.size();
    }
    
    public boolean isQueueEmpty() {
        return actionQueue.isEmpty();
    }
}
