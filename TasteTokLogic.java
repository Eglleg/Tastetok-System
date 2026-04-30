import java.awt.Color;
import java.awt.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

// This file is like the brain of our app!
// It holds all the information about food stalls and helps with colors and pictures.
// Think of it as a big box where we keep all our food stall toys and tools.

class Stall {
    // This is like a toy box for each food stall.
    // It holds all the information about one stall, like its name, food, and picture.
    int id; // A number to identify this stall, like a toy's serial number
    String name; // The stall's name, like "Manong's Grill"
    String desc; // A description, like what the stall is famous for
    String popular; // The most popular food item here
    List<String> items; // A list of all the foods they sell with prices
    List<String> categories; // What type of food they have (sweet, spicy, etc.)
    String price; // Price range: B=budget, M=medium, P=premium
    boolean isFavorite; // True if the user marked this as a favorite
    Image image; // The picture of the stall

    // This is like building a toy stall when we create a new one
    Stall(int id, String name, String desc, String popular, List<String> items, List<String> categories, String price) {
        this.id = id;
        this.name = name;
        this.desc = desc;
        this.popular = popular;
        this.items = items;
        this.categories = categories;
        this.price = price;
        this.isFavorite = false; // New stalls start as not favorites
        this.image = loadStallImage(name); // Load the picture for this stall
    }

    // This helper method finds and loads the picture for a stall
    // It's like finding the right picture for each toy
    private static Image loadStallImage(String stallName) {
        // This map is like a name tag that matches stall names to picture files
        Map<String, String> nameToFile = new HashMap<>();
        nameToFile.put("Manong's Grill", "manong grills.png");
        nameToFile.put("Ilocandia Express", "ilocano express.png");
        nameToFile.put("Sweet Bites Cafe", "sweet bites cafe.png");
        nameToFile.put("Ate's Turo-Turo", "ate turo turo.png");
        nameToFile.put("The Premium Plate", "the premium plate.png");
        nameToFile.put("K-Bites", "k bites.png");
        nameToFile.put("Noodle Nook", "noodle nook.png");
        nameToFile.put("Refresh & Chill", "refresh and chill.png");
        nameToFile.put("Silog Central", "silog central.png");
        nameToFile.put("Pasta Pronto", "pasta pronto.png");

        String fileName = nameToFile.get(stallName);
        if (fileName != null) {
            String fullPath = System.getProperty("user.dir") + File.separator + fileName;
            File file = new File(fullPath);
            if (file.exists()) {
                try {
                    return ImageIO.read(file);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return null; // If no picture found, return nothing
    }
}

class TasteTokLogic {
    // These are like big toy boxes that hold all our data
    // Everyone in the app can use these boxes
    static List<Stall> db = new ArrayList<>(); // The main list of all food stalls
    static List<Stall> recentlyViewed = new ArrayList<>(); // Stalls the user looked at recently
    static LinkedList<String> recentSearchQueries = new LinkedList<>(); // Words the user searched for

    // This special block runs when the app starts
    // It fills our db with all the food stall information
    // Like setting up all the toys in the toy box when you first open it
    static {
        db.add(new Stall(1, "Manong's Grill", "Classic grilled favorites and hearty meals cooked perfectly over charcoal.", "Pork BBQ Silog", Arrays.asList("Pork BBQ Silog|85.00", "Chicken Inasal|95.00", "Pancit Canton|60.00", "Iced Tea|20.00"), Arrays.asList("Savory", "Rice Meals"), "B"));
        db.add(new Stall(2, "Ilocandia Express", "Authentic regional comfort food bringing the taste of the north to you.", "Ilocos Empanada", Arrays.asList("Ilocos Empanada|50.00", "Bagnet Rice Meal|120.00", "Miki Noodles|70.00"), Arrays.asList("Savory", "Spicy", "Rice Meals"), "M"));
        db.add(new Stall(3, "Sweet Bites Cafe", "Your daily dose of sugar and caffeine to get you through your classes.", "Glazed Donut", Arrays.asList("Glazed Donut|35.00", "Chocolate Cake|80.00", "Iced Coffee|65.00", "Milk Tea|75.00"), Arrays.asList("Sweet", "Drinks"), "B"));
        db.add(new Stall(4, "Ate's Turo-Turo", "Affordable home-cooked meals that taste just like your mom's cooking.", "Spicy Bicol Express", Arrays.asList("Spicy Bicol Express|75.00", "Pork Adobo|70.00", "Sinigang|80.00", "Extra Rice|15.00"), Arrays.asList("Spicy", "Savory", "Rice Meals"), "B"));
        db.add(new Stall(5, "The Premium Plate", "High-end campus dining offering a gourmet experience for special days.", "Sizzling Steak", Arrays.asList("Sizzling Steak|250.00", "Carbonara|180.00", "Mango Shake|90.00"), Arrays.asList("Savory", "Drinks"), "P"));
        db.add(new Stall(6, "K-Bites", "Trendy Korean street food perfect for quick snacking between classes.", "Spicy Tteokbokki", Arrays.asList("Spicy Tteokbokki|110.00", "Cheese Corndog|85.00", "Kimbap|95.00", "Fish Cake Soup|65.00"), Arrays.asList("Savory", "Spicy"), "M"));
        db.add(new Stall(7, "Noodle Nook", "Build-your-own noodle bowls with rich broths and fresh toppings.", "Beef Mami", Arrays.asList("Beef Mami|90.00", "Chicken Ramen|120.00", "Spicy Seafood Noodles|140.00", "Fried Dumplings|60.00"), Arrays.asList("Savory", "Spicy"), "M"));
        db.add(new Stall(8, "Refresh & Chill", "Ice-cold fruit shakes, frappes, and classic coolers to beat the campus heat.", "Mango Graham Shake", Arrays.asList("Mango Graham Shake|85.00", "Buko Pandan|70.00", "Iced Latte|95.00", "Cucumber Lemonade|50.00"), Arrays.asList("Sweet", "Drinks"), "B"));
        db.add(new Stall(9, "Silog Central", "All-day breakfast favorites served with garlic rice and a perfect sunny-side-up egg.", "Tapsilog", Arrays.asList("Tapsilog|95.00", "Tocilog|85.00", "Bangsilog|110.00", "Hotdog Sandwich|45.00"), Arrays.asList("Savory", "Rice Meals"), "B"));
        db.add(new Stall(10, "Pasta Pronto", "Quick, creamy, and meaty pasta dishes served with a side of garlic bread.", "Creamy Carbonara", Arrays.asList("Creamy Carbonara|120.00", "Baked Mac|130.00", "Spaghetti Bolognese|110.00", "Iced Tea|30.00"), Arrays.asList("Savory", "Drinks"), "M"));
    }

    // This method gives us the color for each food category
    // Like choosing what color crayon to use for each type of food
    static String getCategoryHex(String cat) {
        switch (cat) {
            case "Savory": return "#d35400"; // Orange for tasty foods
            case "Sweet": return "#9b59b6"; // Purple for sugary treats
            case "Spicy": return "#e74c3c"; // Red for hot foods
            case "Drinks": return "#2980b9"; // Blue for drinks
            case "Rice Meals": return "#27ae60"; // Green for rice dishes
            default: return "#7f8c8d"; // Gray for anything else
        }
    }

    // This method picks the right color for price ranges
    // Like using different colored stickers for cheap vs expensive toys
    static Color getPriceColor(String price) {
        switch(price) {
            case "B": return Color.decode("#d6a13a"); // Gold for budget prices
            case "M": return Color.decode("#3498db"); // Blue for medium prices
            case "P": return Color.decode("#d35400"); // Orange for premium prices
            default: return Color.decode("#d66841"); // Default orange
        }
    }

    // This method turns price codes into words that are easy to read
    // Like saying "cheap" instead of "B"
    static String getPriceText(String price) {
        switch(price) {
            case "B": return "₱ 50 - 99"; // Budget range
            case "M": return "₱ 100 - 199"; // Medium range
            case "P": return "₱ 200+"; // Premium range
            default: return "₱"; // Just the peso sign
        }
    }

    // This method finds and loads the app's logo picture
    // Like finding the main picture for our toy collection
    static Image loadLogoImage() {
        // Try different places where the logo might be
        String[] possiblePaths = {"Logo.png", "src/Logo.png", "bin/Logo.png", "../Logo.png"};
        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) return new ImageIcon(file.getAbsolutePath()).getImage();
        }
        return null; // If we can't find it, return nothing
    }
}
