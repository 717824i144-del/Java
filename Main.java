package assignment;
import java.util.*;

class Subscriber {
 private int id;
 private String name;
 private String email;
 private String deliveryAddress;
 private Plan activePlan;

 public Subscriber(int id, String name, String email, String deliveryAddress, Plan activePlan) {
     this.id = id;
     this.name = name;
     this.email = email;
     this.deliveryAddress = deliveryAddress;
     this.activePlan = activePlan;
 }

 public int getId() { return id; }
 public String getName() { return name; }
 public String getEmail() { return email; }
 public String getDeliveryAddress() { return deliveryAddress; }
 public Plan getActivePlan() { return activePlan; }

 public void setActivePlan(Plan activePlan) { this.activePlan = activePlan; }

 public void printDetails() {
     System.out.println("Subscriber: " + name + " (" + email + "), Plan: " + activePlan.getName());
 }
}
abstract class Plan {
 protected int planId;
 protected String name;
 protected int mealsPerWeek;
 protected double pricePerMeal;
 protected String cuisinePrefs;

 public Plan(int planId, String name, int mealsPerWeek, double pricePerMeal, String cuisinePrefs) {
     this.planId = planId;
     this.name = name;
     this.mealsPerWeek = mealsPerWeek;
     this.pricePerMeal = pricePerMeal;
     this.cuisinePrefs = cuisinePrefs;
 }

 public String getName() { return name; }
 public double getPricePerMeal() { return pricePerMeal; }

 public abstract double computeTotal(int portions);
 public abstract double deliveryFee(Order order);

 public void printPlan() {
     System.out.println(planId + " - " + name + " (" + cuisinePrefs + "), Meals/Week: " 
                        + mealsPerWeek + ", Price/Meal: " + pricePerMeal);
 }
}


class VegPlan extends Plan {
 public VegPlan(int planId, String name, int mealsPerWeek, double pricePerMeal, String cuisinePrefs) {
     super(planId, name, mealsPerWeek, pricePerMeal, cuisinePrefs);
 }
public double computeTotal(int portions) {
     return portions * pricePerMeal;
 }
public double deliveryFee(Order order) {
     return 30; 
 }
}

class NonVegPlan extends Plan {
 public NonVegPlan(int planId, String name, int mealsPerWeek, double pricePerMeal, String cuisinePrefs) {
     super(planId, name, mealsPerWeek, pricePerMeal, cuisinePrefs);
 }
public double computeTotal(int portions) {
     return portions * pricePerMeal + 50; // Handling fee
 }
public double deliveryFee(Order order) {
     return 40; 
 }
}

class FamilyPlan extends Plan {
 public FamilyPlan(int planId, String name, int mealsPerWeek, double pricePerMeal, String cuisinePrefs) {
     super(planId, name, mealsPerWeek, pricePerMeal, cuisinePrefs);
 }
public double computeTotal(int portions) {
     return portions * pricePerMeal * 0.9; // 10% discount
 }
public double deliveryFee(Order order) {
     return 0; // Free delivery
 }
}

class Order {
 private int orderId;
 private Subscriber subscriber;
 private int weekOfYear;
 private Map<String, Integer> selectedMeals; 
 private String status;
 private double total;

 public Order(int orderId, Subscriber subscriber, int weekOfYear) {
     this.orderId = orderId;
     this.subscriber = subscriber;
     this.weekOfYear = weekOfYear;
     this.selectedMeals = new HashMap<>();
     this.status = "Created";
     this.total = 0.0;
 }

public void addMeal(String mealName) {
     addMeal(mealName, 1);
 }
 public void addMeal(String mealName, int portionSize) {
     selectedMeals.put(mealName, selectedMeals.getOrDefault(mealName, 0) + portionSize);
 }

 public void computeTotal() {
     int totalMeals = selectedMeals.values().stream().mapToInt(Integer::intValue).sum();
     total = subscriber.getActivePlan().computeTotal(totalMeals) 
             + subscriber.getActivePlan().deliveryFee(this);
 }

 public void applyCoupon(double discount) {
     total -= discount;
 }

 public void updateStatus(String newStatus) {
     this.status = newStatus;
 }

 public double getTotal() { return total; }
 public String getStatus() { return status; }

 public void printOrder() {
     System.out.println("Order #" + orderId + " | Subscriber: " + subscriber.getName()
             + " | Meals: " + selectedMeals + " | Total: " + total + " | Status: " + status);
 }
}

class MealKitService {
 private List<String> menu;
 private List<Order> orders;

 public MealKitService() {
     menu = new ArrayList<>();
     orders = new ArrayList<>();
 }

 public void createMenu() {
     menu.add("Paneer Butter Masala");
     menu.add("Veg Biryani");
     menu.add("Chicken Curry");
     menu.add("Fish Fry");
     menu.add("Pasta Alfredo");
     menu.add("GrilledChicken");
     menu.add("Chicken Biriyani");
 }

 public void printMenu() {
     System.out.println("Weekly Menu: " + menu);
 }

 public void addOrder(Order order) {
     orders.add(order);
 }

 public void substituteMeal(Order order, String oldMeal, String newMeal) {
     order.addMeal(newMeal);
 }

 public void scheduleDelivery(Order order) {
     order.updateStatus("Scheduled for Delivery");
 }

 public void dispatchOrder(Order order) {
     order.updateStatus("Dispatched");
 }

 public void markDelivered(Order order) {
     order.updateStatus("Delivered");
 }

 public void printOrders() {
     for (Order o : orders) {
         o.printOrder();
     }
 }

 public double computeWeeklyRevenue(int week) {
     return orders.stream()
             .filter(o -> o.getStatus().equals("Delivered"))
             .mapToDouble(Order::getTotal)
             .sum();
 }
}

public class Main{
 public static void main(String[] args) {
     MealKitService service = new MealKitService();
     service.createMenu();
     service.printMenu();

     Plan vegPlan = new VegPlan(1, "Green Delight", 4, 50, "Veg");
     Plan nonVegPlan = new NonVegPlan(2, "Protein Plus", 4, 70, "Non-Veg");
     Plan familyPlan = new FamilyPlan(3, "Family Feast", 6, 45, "Mixed");

     Subscriber s1 = new Subscriber(101, "Aarav", "aarav@mail.com", "Bangalore", vegPlan);
     Subscriber s2 = new Subscriber(102, "Diya", "diya@mail.com", "Chennai", nonVegPlan);

     Order order1 = new Order(201, s1, 36);
     order1.addMeal("Paneer Butter Masala");
     order1.addMeal("Veg Biryani", 2);
     order1.computeTotal();
     order1.applyCoupon(20);
     service.addOrder(order1);

     Order order2 = new Order(202, s2, 36);
     order2.addMeal("Chicken Curry", 2);
     order2.addMeal("Fish Fry", 1);
     order2.computeTotal();
     service.addOrder(order2);

     service.scheduleDelivery(order1);
     service.dispatchOrder(order1);
     service.markDelivered(order1);

     service.scheduleDelivery(order2);
     service.dispatchOrder(order2);
     service.markDelivered(order2);

     System.out.println("\n--- Orders ---");
     service.printOrders();

     double revenue = service.computeWeeklyRevenue(36);
     System.out.println("\nWeekly Revenue: " + revenue);
 }
}
