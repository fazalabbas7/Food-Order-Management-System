package org.abbas.ordermgmt.config;

import org.abbas.ordermgmt.model.*;
import org.abbas.ordermgmt.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal; // Import BigDecimal
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Initialize Admin User
        if (userRepository.findByEmail("admin@restaurant.com").isEmpty()) { // Check if admin exists
            User admin = new User();
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@restaurant.com");
            admin.setFullName("System Administrator");
            admin.setPhoneNumber("+1234567890");
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }

        // Initialize Categories
        Category appetizers = categoryRepository.findByName("Appetizers")
                .orElseGet(() -> {
                    Category cat = new Category();
                    cat.setName("Appetizers");
                    cat.setDescription("Start your meal with our delicious appetizers");
                    cat.setActive(true);
                    return categoryRepository.save(cat);
                });

        Category mainCourse = categoryRepository.findByName("Main Course")
                .orElseGet(() -> {
                    Category cat = new Category();
                    cat.setName("Main Course");
                    cat.setDescription("Hearty main dishes");
                    cat.setActive(true);
                    return categoryRepository.save(cat);
                });

        Category desserts = categoryRepository.findByName("Desserts")
                .orElseGet(() -> {
                    Category cat = new Category();
                    cat.setName("Desserts");
                    cat.setDescription("Sweet treats to end your meal");
                    cat.setActive(true);
                    return categoryRepository.save(cat);
                });

        Category beverages = categoryRepository.findByName("Beverages")
                .orElseGet(() -> {
                    Category cat = new Category();
                    cat.setName("Beverages");
                    cat.setDescription("Refreshing drinks");
                    cat.setActive(true);
                    return categoryRepository.save(cat);
                });


        // Initialize Menu Items
        // Appetizers
        if (menuItemRepository.findByName("Spring Rolls").isEmpty()) {
            MenuItem springRolls = new MenuItem();
            springRolls.setName("Spring Rolls");
            springRolls.setDescription("Crispy vegetable spring rolls with sweet chili sauce");
            springRolls.setPrice(BigDecimal.valueOf(450.0));
            springRolls.setAvailable(true);
            springRolls.setPreparationTime(15);
            springRolls.setCategory(appetizers);
            springRolls.setImageUrl("/images/menu-items/spring-rolls.jpg");
            menuItemRepository.save(springRolls);
        }

        if (menuItemRepository.findByName("Garlic Bread").isEmpty()) {
            MenuItem garlicBread = new MenuItem();
            garlicBread.setName("Garlic Bread");
            garlicBread.setDescription("Toasted bread with garlic butter and herbs");
            garlicBread.setPrice(BigDecimal.valueOf(350.0));
            garlicBread.setAvailable(true);
            garlicBread.setPreparationTime(10);
            garlicBread.setCategory(appetizers);
            garlicBread.setImageUrl("/images/menu-items/garlic-bread.jpg");
            menuItemRepository.save(garlicBread);
        }

        if (menuItemRepository.findByName("Chicken Wings").isEmpty()) {
            MenuItem chickenWings = new MenuItem();
            chickenWings.setName("Chicken Wings");
            chickenWings.setDescription("Crispy chicken wings with your choice of sauce");
            chickenWings.setPrice(BigDecimal.valueOf(600.0));
            chickenWings.setAvailable(true);
            chickenWings.setPreparationTime(20);
            chickenWings.setCategory(appetizers);
            chickenWings.setImageUrl("/images/menu-items/chicken-wings.jpg");
            menuItemRepository.save(chickenWings);
        }

        if (menuItemRepository.findByName("French Fries").isEmpty()) {
            MenuItem frenchFries = new MenuItem();
            frenchFries.setName("French Fries");
            frenchFries.setDescription("Golden crispy french fries");
            frenchFries.setPrice(BigDecimal.valueOf(250.0));
            frenchFries.setAvailable(true);
            frenchFries.setPreparationTime(10);
            frenchFries.setCategory(appetizers);
            frenchFries.setImageUrl("/images/menu-items/french-fries.jpg");
            menuItemRepository.save(frenchFries);
        }

        if (menuItemRepository.findByName("Onion Rings").isEmpty()) {
            MenuItem onionRings = new MenuItem();
            onionRings.setName("Onion Rings");
            onionRings.setDescription("Crispy battered onion rings");
            onionRings.setPrice(BigDecimal.valueOf(300.0));
            onionRings.setAvailable(true);
            onionRings.setPreparationTime(12);
            onionRings.setCategory(appetizers);
            onionRings.setImageUrl("/images/menu-items/onion-rings.jpg");
            menuItemRepository.save(onionRings);
        }

        if (menuItemRepository.findByName("Mozzarella Sticks").isEmpty()) {
            MenuItem mozzarellaSticks = new MenuItem();
            mozzarellaSticks.setName("Mozzarella Sticks");
            mozzarellaSticks.setDescription("Fried mozzarella sticks with marinara sauce");
            mozzarellaSticks.setPrice(BigDecimal.valueOf(500.0));
            mozzarellaSticks.setAvailable(true);
            mozzarellaSticks.setPreparationTime(15);
            mozzarellaSticks.setCategory(appetizers);
            mozzarellaSticks.setImageUrl("/images/menu-items/mozzarella-sticks.jpg");
            menuItemRepository.save(mozzarellaSticks);
        }

        if (menuItemRepository.findByName("Bruschetta").isEmpty()) {
            MenuItem bruschetta = new MenuItem();
            bruschetta.setName("Bruschetta");
            bruschetta.setDescription("Toasted bread with fresh tomatoes, basil, and garlic");
            bruschetta.setPrice(BigDecimal.valueOf(400.0));
            bruschetta.setAvailable(true);
            bruschetta.setPreparationTime(10);
            bruschetta.setCategory(appetizers);
            bruschetta.setImageUrl("/images/menu-items/bruschetta.jpg");
            menuItemRepository.save(bruschetta);
        }

        if (menuItemRepository.findByName("Nachos").isEmpty()) {
            MenuItem nachos = new MenuItem();
            nachos.setName("Nachos");
            nachos.setDescription("Crispy tortilla chips with melted cheese and jalapeños");
            nachos.setPrice(BigDecimal.valueOf(700.0));
            nachos.setAvailable(true);
            nachos.setPreparationTime(18);
            nachos.setCategory(appetizers);
            nachos.setImageUrl("/images/menu-items/nachos.jpg");
            menuItemRepository.save(nachos);
        }

        if (menuItemRepository.findByName("Stuffed Mushrooms").isEmpty()) {
            MenuItem stuffedMushrooms = new MenuItem();
            stuffedMushrooms.setName("Stuffed Mushrooms");
            stuffedMushrooms.setDescription("Mushrooms stuffed with herbs and cheese");
            stuffedMushrooms.setPrice(BigDecimal.valueOf(550.0));
            stuffedMushrooms.setAvailable(true);
            stuffedMushrooms.setPreparationTime(20);
            stuffedMushrooms.setCategory(appetizers);
            stuffedMushrooms.setImageUrl("/images/menu-items/stuffed-mushrooms.jpg");
            menuItemRepository.save(stuffedMushrooms);
        }

        if (menuItemRepository.findByName("Shrimp Cocktail").isEmpty()) {
            MenuItem shrimpCocktail = new MenuItem();
            shrimpCocktail.setName("Shrimp Cocktail");
            shrimpCocktail.setDescription("Chilled shrimp with tangy cocktail sauce");
            shrimpCocktail.setPrice(BigDecimal.valueOf(800.0));
            shrimpCocktail.setAvailable(true);
            shrimpCocktail.setPreparationTime(15);
            shrimpCocktail.setCategory(appetizers);
            shrimpCocktail.setImageUrl("/images/menu-items/shrimp-cocktail.jpg");
            menuItemRepository.save(shrimpCocktail);
        }

        if (menuItemRepository.findByName("Caesar Salad").isEmpty()) {
            MenuItem caesarSalad = new MenuItem();
            caesarSalad.setName("Caesar Salad");
            caesarSalad.setDescription("Fresh romaine lettuce with Caesar dressing and croutons");
            caesarSalad.setPrice(BigDecimal.valueOf(600.0));
            caesarSalad.setAvailable(true);
            caesarSalad.setPreparationTime(10);
            caesarSalad.setCategory(appetizers);
            caesarSalad.setImageUrl("/images/menu-items/caesar-salad.jpg");
            menuItemRepository.save(caesarSalad);
        }

        if (menuItemRepository.findByName("Mini Tacos").isEmpty()) {
            MenuItem miniTacos = new MenuItem();
            miniTacos.setName("Mini Tacos");
            miniTacos.setDescription("Bite-sized tacos with various fillings");
            miniTacos.setPrice(BigDecimal.valueOf(650.0));
            miniTacos.setAvailable(true);
            miniTacos.setPreparationTime(18);
            miniTacos.setCategory(appetizers);
            miniTacos.setImageUrl("/images/menu-items/mini-tacos.jpg");
            menuItemRepository.save(miniTacos);
        }

        // Main Course
        if (menuItemRepository.findByName("Grilled Chicken Breast").isEmpty()) {
            MenuItem grilledChicken = new MenuItem();
            grilledChicken.setName("Grilled Chicken Breast");
            grilledChicken.setDescription("Juicy grilled chicken with roasted vegetables");
            grilledChicken.setPrice(BigDecimal.valueOf(1200.0));
            grilledChicken.setAvailable(true);
            grilledChicken.setPreparationTime(25);
            grilledChicken.setCategory(mainCourse);
            grilledChicken.setImageUrl("/images/menu-items/grilled-chicken.jpg");
            menuItemRepository.save(grilledChicken);
        }

        if (menuItemRepository.findByName("Spaghetti Carbonara").isEmpty()) {
            MenuItem pasta = new MenuItem();
            pasta.setName("Spaghetti Carbonara");
            pasta.setDescription("Classic Italian pasta with creamy sauce and bacon");
            pasta.setPrice(BigDecimal.valueOf(950.0));
            pasta.setAvailable(true);
            pasta.setPreparationTime(20);
            pasta.setCategory(mainCourse);
            pasta.setImageUrl("/images/menu-items/spaghetti-carbonara.jpg");
            menuItemRepository.save(pasta);
        }

        if (menuItemRepository.findByName("Grilled Steak").isEmpty()) {
            MenuItem steak = new MenuItem();
            steak.setName("Grilled Steak");
            steak.setDescription("Premium cut steak with mashed potatoes");
            steak.setPrice(BigDecimal.valueOf(2200.0));
            steak.setAvailable(true);
            steak.setPreparationTime(30);
            steak.setCategory(mainCourse);
            steak.setImageUrl("/images/menu-items/grilled-steak.jpg");
            menuItemRepository.save(steak);
        }

        if (menuItemRepository.findByName("Chicken Alfredo").isEmpty()) {
            MenuItem chickenAlfredo = new MenuItem();
            chickenAlfredo.setName("Chicken Alfredo");
            chickenAlfredo.setDescription("Creamy fettuccine alfredo with tender chicken");
            chickenAlfredo.setPrice(BigDecimal.valueOf(1100.0));
            chickenAlfredo.setAvailable(true);
            chickenAlfredo.setPreparationTime(25);
            chickenAlfredo.setCategory(mainCourse);
            chickenAlfredo.setImageUrl("/images/menu-items/chicken-alfredo.jpg");
            menuItemRepository.save(chickenAlfredo);
        }

        if (menuItemRepository.findByName("Beef Burger").isEmpty()) {
            MenuItem beefBurger = new MenuItem();
            beefBurger.setName("Beef Burger");
            beefBurger.setDescription("Classic beef burger with cheese and fresh vegetables");
            beefBurger.setPrice(BigDecimal.valueOf(850.0));
            beefBurger.setAvailable(true);
            beefBurger.setPreparationTime(20);
            beefBurger.setCategory(mainCourse);
            beefBurger.setImageUrl("/images/menu-items/beef-burger.jpg");
            menuItemRepository.save(beefBurger);
        }

        if (menuItemRepository.findByName("Grilled Salmon").isEmpty()) {
            MenuItem grilledSalmon = new MenuItem();
            grilledSalmon.setName("Grilled Salmon");
            grilledSalmon.setDescription("Pan-seared salmon with lemon-dill sauce and asparagus");
            grilledSalmon.setPrice(BigDecimal.valueOf(1500.0));
            grilledSalmon.setAvailable(true);
            grilledSalmon.setPreparationTime(28);
            grilledSalmon.setCategory(mainCourse);
            grilledSalmon.setImageUrl("/images/menu-items/grilled-salmon.jpg");
            menuItemRepository.save(grilledSalmon);
        }

        if (menuItemRepository.findByName("Vegetable Stir Fry").isEmpty()) {
            MenuItem vegetableStirFry = new MenuItem();
            vegetableStirFry.setName("Vegetable Stir Fry");
            vegetableStirFry.setDescription("Fresh seasonal vegetables stir-fried in a savory sauce");
            vegetableStirFry.setPrice(BigDecimal.valueOf(750.0));
            vegetableStirFry.setAvailable(true);
            vegetableStirFry.setPreparationTime(20);
            vegetableStirFry.setCategory(mainCourse);
            vegetableStirFry.setImageUrl("/images/menu-items/vegetable-stir-fry.jpg");
            menuItemRepository.save(vegetableStirFry);
        }

        if (menuItemRepository.findByName("BBQ Ribs").isEmpty()) {
            MenuItem bbqRibs = new MenuItem();
            bbqRibs.setName("BBQ Ribs");
            bbqRibs.setDescription("Slow-cooked BBQ ribs with a smoky glaze");
            bbqRibs.setPrice(BigDecimal.valueOf(1800.0));
            bbqRibs.setAvailable(true);
            bbqRibs.setPreparationTime(40);
            bbqRibs.setCategory(mainCourse);
            bbqRibs.setImageUrl("/images/menu-items/bbq-ribs.jpg");
            menuItemRepository.save(bbqRibs);
        }

        if (menuItemRepository.findByName("Chicken Curry").isEmpty()) {
            MenuItem chickenCurry = new MenuItem();
            chickenCurry.setName("Chicken Curry");
            chickenCurry.setDescription("Rich and flavorful chicken curry with rice");
            chickenCurry.setPrice(BigDecimal.valueOf(900.0));
            chickenCurry.setAvailable(true);
            chickenCurry.setPreparationTime(30);
            chickenCurry.setCategory(mainCourse);
            chickenCurry.setImageUrl("/images/menu-items/chicken-curry.jpg");
            menuItemRepository.save(chickenCurry);
        }

        if (menuItemRepository.findByName("Beef Stroganoff").isEmpty()) {
            MenuItem beefStroganoff = new MenuItem();
            beefStroganoff.setName("Beef Stroganoff");
            beefStroganoff.setDescription("Tender beef strips in a creamy mushroom sauce");
            beefStroganoff.setPrice(BigDecimal.valueOf(1300.0));
            beefStroganoff.setAvailable(true);
            beefStroganoff.setPreparationTime(35);
            beefStroganoff.setCategory(mainCourse);
            beefStroganoff.setImageUrl("/images/menu-items/beef-stroganoff.jpg");
            menuItemRepository.save(beefStroganoff);
        }

        if (menuItemRepository.findByName("Mushroom Risotto").isEmpty()) {
            MenuItem mushroomRisotto = new MenuItem();
            mushroomRisotto.setName("Mushroom Risotto");
            mushroomRisotto.setDescription("Creamy Arborio rice with assorted mushrooms and parmesan");
            mushroomRisotto.setPrice(BigDecimal.valueOf(1000.0));
            mushroomRisotto.setAvailable(true);
            mushroomRisotto.setPreparationTime(25);
            mushroomRisotto.setCategory(mainCourse);
            mushroomRisotto.setImageUrl("/images/menu-items/mushroom-risotto.jpg");
            menuItemRepository.save(mushroomRisotto);
        }

        if (menuItemRepository.findByName("Grilled Lamb Chops").isEmpty()) {
            MenuItem grilledLambChops = new MenuItem();
            grilledLambChops.setName("Grilled Lamb Chops");
            grilledLambChops.setDescription("Tender lamb chops with rosemary and garlic");
            grilledLambChops.setPrice(BigDecimal.valueOf(2500.0));
            grilledLambChops.setAvailable(true);
            grilledLambChops.setPreparationTime(35);
            grilledLambChops.setCategory(mainCourse);
            grilledLambChops.setImageUrl("/images/menu-items/grilled-lamb-chops.jpg");
            menuItemRepository.save(grilledLambChops);
        }

        if (menuItemRepository.findByName("Pasta Primavera").isEmpty()) {
            MenuItem pastaPrimavera = new MenuItem();
            pastaPrimavera.setName("Pasta Primavera");
            pastaPrimavera.setDescription("Pasta with fresh spring vegetables in a light sauce");
            pastaPrimavera.setPrice(BigDecimal.valueOf(850.0));
            pastaPrimavera.setAvailable(true);
            pastaPrimavera.setPreparationTime(20);
            pastaPrimavera.setCategory(mainCourse);
            pastaPrimavera.setImageUrl("/images/menu-items/pasta-primavera.jpg");
            menuItemRepository.save(pastaPrimavera);
        }

        // Desserts
        if (menuItemRepository.findByName("Chocolate Lava Cake").isEmpty()) {
            MenuItem chocolateCake = new MenuItem();
            chocolateCake.setName("Chocolate Lava Cake");
            chocolateCake.setDescription("Warm chocolate cake with molten center");
            chocolateCake.setPrice(BigDecimal.valueOf(550.0));
            chocolateCake.setAvailable(true);
            chocolateCake.setPreparationTime(15);
            chocolateCake.setCategory(desserts);
            chocolateCake.setImageUrl("/images/menu-items/chocolate-lava-cake.jpg");
            menuItemRepository.save(chocolateCake);
        }

        if (menuItemRepository.findByName("Ice Cream Sundae").isEmpty()) {
            MenuItem iceCream = new MenuItem();
            iceCream.setName("Ice Cream Sundae");
            iceCream.setDescription("Vanilla ice cream with chocolate sauce and toppings");
            iceCream.setPrice(BigDecimal.valueOf(400.0));
            iceCream.setAvailable(true);
            iceCream.setPreparationTime(5);
            iceCream.setCategory(desserts);
            iceCream.setImageUrl("/images/menu-items/ice-cream-sundae.jpg");
            menuItemRepository.save(iceCream);
        }

        if (menuItemRepository.findByName("Tiramisu").isEmpty()) {
            MenuItem tiramisu = new MenuItem();
            tiramisu.setName("Tiramisu");
            tiramisu.setDescription("Classic Italian coffee-flavored dessert");
            tiramisu.setPrice(BigDecimal.valueOf(600.0));
            tiramisu.setAvailable(true);
            tiramisu.setPreparationTime(10);
            tiramisu.setCategory(desserts);
            tiramisu.setImageUrl("/images/menu-items/tiramisu.jpg");
            menuItemRepository.save(tiramisu);
        }

        if (menuItemRepository.findByName("Cheesecake").isEmpty()) {
            MenuItem cheesecake = new MenuItem();
            cheesecake.setName("Cheesecake");
            cheesecake.setDescription("Creamy New York style cheesecake");
            cheesecake.setPrice(BigDecimal.valueOf(500.0));
            cheesecake.setAvailable(true);
            cheesecake.setPreparationTime(8);
            cheesecake.setCategory(desserts);
            cheesecake.setImageUrl("/images/menu-items/cheesecake.jpg");
            menuItemRepository.save(cheesecake);
        }

        if (menuItemRepository.findByName("Apple Pie").isEmpty()) {
            MenuItem applePie = new MenuItem();
            applePie.setName("Apple Pie");
            applePie.setDescription("Warm apple pie with a scoop of vanilla ice cream");
            applePie.setPrice(BigDecimal.valueOf(450.0));
            applePie.setAvailable(true);
            applePie.setPreparationTime(15);
            applePie.setCategory(desserts);
            applePie.setImageUrl("/images/menu-items/apple-pie.jpg");
            menuItemRepository.save(applePie);
        }

        if (menuItemRepository.findByName("Brownie").isEmpty()) {
            MenuItem brownie = new MenuItem();
            brownie.setName("Brownie");
            brownie.setDescription("Rich chocolate brownie with walnuts");
            brownie.setPrice(BigDecimal.valueOf(350.0));
            brownie.setAvailable(true);
            brownie.setPreparationTime(5);
            brownie.setCategory(desserts);
            brownie.setImageUrl("/images/menu-items/brownie.jpg");
            menuItemRepository.save(brownie);
        }

        if (menuItemRepository.findByName("Creme Brulee").isEmpty()) {
            MenuItem cremeBrulee = new MenuItem();
            cremeBrulee.setName("Creme Brulee");
            cremeBrulee.setDescription("Classic French custard with a caramelized sugar topping");
            cremeBrulee.setPrice(BigDecimal.valueOf(580.0));
            cremeBrulee.setAvailable(true);
            cremeBrulee.setPreparationTime(10);
            cremeBrulee.setCategory(desserts);
            cremeBrulee.setImageUrl("/images/menu-items/creme-brulee.jpg");
            menuItemRepository.save(cremeBrulee);
        }

        if (menuItemRepository.findByName("Chocolate Mousse").isEmpty()) {
            MenuItem chocolateMousse = new MenuItem();
            chocolateMousse.setName("Chocolate Mousse");
            chocolateMousse.setDescription("Light and airy chocolate mousse");
            chocolateMousse.setPrice(BigDecimal.valueOf(480.0));
            chocolateMousse.setAvailable(true);
            chocolateMousse.setPreparationTime(7);
            chocolateMousse.setCategory(desserts);
            chocolateMousse.setImageUrl("/images/menu-items/chocolate-mousse.jpg");
            menuItemRepository.save(chocolateMousse);
        }

        if (menuItemRepository.findByName("Fruit Tart").isEmpty()) {
            MenuItem fruitTart = new MenuItem();
            fruitTart.setName("Fruit Tart");
            fruitTart.setDescription("Fresh fruit tart with pastry cream");
            fruitTart.setPrice(BigDecimal.valueOf(520.0));
            fruitTart.setAvailable(true);
            fruitTart.setPreparationTime(10);
            fruitTart.setCategory(desserts);
            fruitTart.setImageUrl("/images/menu-items/fruit-tart.jpg");
            menuItemRepository.save(fruitTart);
        }

        if (menuItemRepository.findByName("Pancakes").isEmpty()) {
            MenuItem pancakes = new MenuItem();
            pancakes.setName("Pancakes");
            pancakes.setDescription("Fluffy pancakes with maple syrup and berries");
            pancakes.setPrice(BigDecimal.valueOf(400.0));
            pancakes.setAvailable(true);
            pancakes.setPreparationTime(15);
            pancakes.setCategory(desserts);
            pancakes.setImageUrl("/images/menu-items/pancakes.jpg");
            menuItemRepository.save(pancakes);
        }

        if (menuItemRepository.findByName("Waffles").isEmpty()) {
            MenuItem waffles = new MenuItem();
            waffles.setName("Waffles");
            waffles.setDescription("Crispy waffles with whipped cream and chocolate sauce");
            waffles.setPrice(BigDecimal.valueOf(420.0));
            waffles.setAvailable(true);
            waffles.setPreparationTime(15);
            waffles.setCategory(desserts);
            waffles.setImageUrl("/images/menu-items/waffles.jpg");
            menuItemRepository.save(waffles);
        }

        if (menuItemRepository.findByName("Baklava").isEmpty()) {
            MenuItem baklava = new MenuItem();
            baklava.setName("Baklava");
            baklava.setDescription("Sweet pastry made of layers of filo filled with chopped nuts");
            baklava.setPrice(BigDecimal.valueOf(380.0));
            baklava.setAvailable(true);
            baklava.setPreparationTime(10);
            baklava.setCategory(desserts);
            baklava.setImageUrl("/images/menu-items/baklava.jpg");
            menuItemRepository.save(baklava);
        }

        // Beverages
        if (menuItemRepository.findByName("Cola").isEmpty()) {
            MenuItem cola = new MenuItem();
            cola.setName("Cola");
            cola.setDescription("Refreshing cola drink");
            cola.setPrice(BigDecimal.valueOf(120.0));
            cola.setAvailable(true);
            cola.setPreparationTime(2);
            cola.setCategory(beverages);
            cola.setImageUrl("/images/menu-items/cola.jpg");
            menuItemRepository.save(cola);
        }

        if (menuItemRepository.findByName("Fresh Orange Juice").isEmpty()) {
            MenuItem freshJuice = new MenuItem();
            freshJuice.setName("Fresh Orange Juice");
            freshJuice.setDescription("Freshly squeezed orange juice");
            freshJuice.setPrice(BigDecimal.valueOf(280.0));
            freshJuice.setAvailable(true);
            freshJuice.setPreparationTime(5);
            freshJuice.setCategory(beverages);
            freshJuice.setImageUrl("/images/menu-items/orange-juice.jpg");
            menuItemRepository.save(freshJuice);
        }

        if (menuItemRepository.findByName("Lemonade").isEmpty()) {
            MenuItem lemonade = new MenuItem();
            lemonade.setName("Lemonade");
            lemonade.setDescription("Classic homemade lemonade");
            lemonade.setPrice(BigDecimal.valueOf(200.0));
            lemonade.setAvailable(true);
            lemonade.setPreparationTime(5);
            lemonade.setCategory(beverages);
            lemonade.setImageUrl("/images/menu-items/lemonade.jpg");
            menuItemRepository.save(lemonade);
        }

        if (menuItemRepository.findByName("Iced Tea").isEmpty()) {
            MenuItem icedTea = new MenuItem();
            icedTea.setName("Iced Tea");
            icedTea.setDescription("Chilled black tea with lemon");
            icedTea.setPrice(BigDecimal.valueOf(180.0));
            icedTea.setAvailable(true);
            icedTea.setPreparationTime(5);
            icedTea.setCategory(beverages);
            icedTea.setImageUrl("/images/menu-items/iced-tea.jpg");
            menuItemRepository.save(icedTea);
        }

        if (menuItemRepository.findByName("Coffee").isEmpty()) {
            MenuItem coffee = new MenuItem();
            coffee.setName("Coffee");
            coffee.setDescription("Freshly brewed hot coffee");
            coffee.setPrice(BigDecimal.valueOf(250.0));
            coffee.setAvailable(true);
            coffee.setPreparationTime(5);
            coffee.setCategory(beverages);
            coffee.setImageUrl("/images/menu-items/coffee.jpg");
            menuItemRepository.save(coffee);
        }

        if (menuItemRepository.findByName("Milkshake").isEmpty()) {
            MenuItem milkshake = new MenuItem();
            milkshake.setName("Milkshake");
            milkshake.setDescription("Creamy milkshake in various flavors");
            milkshake.setPrice(BigDecimal.valueOf(350.0));
            milkshake.setAvailable(true);
            milkshake.setPreparationTime(7);
            milkshake.setCategory(beverages);
            milkshake.setImageUrl("/images/menu-items/milkshake.jpg");
            menuItemRepository.save(milkshake);
        }

        if (menuItemRepository.findByName("Smoothie").isEmpty()) {
            MenuItem smoothie = new MenuItem();
            smoothie.setName("Smoothie");
            smoothie.setDescription("Healthy fruit smoothie");
            smoothie.setPrice(BigDecimal.valueOf(300.0));
            smoothie.setAvailable(true);
            smoothie.setPreparationTime(7);
            smoothie.setCategory(beverages);
            smoothie.setImageUrl("/images/menu-items/smoothie.jpg");
            menuItemRepository.save(smoothie);
        }

        if (menuItemRepository.findByName("Green Tea").isEmpty()) {
            MenuItem greenTea = new MenuItem();
            greenTea.setName("Green Tea");
            greenTea.setDescription("Soothing hot green tea");
            greenTea.setPrice(BigDecimal.valueOf(150.0));
            greenTea.setAvailable(true);
            greenTea.setPreparationTime(3);
            greenTea.setCategory(beverages);
            greenTea.setImageUrl("/images/menu-items/green-tea.jpg");
            menuItemRepository.save(greenTea);
        }

        if (menuItemRepository.findByName("Mango Juice").isEmpty()) {
            MenuItem mangoJuice = new MenuItem();
            mangoJuice.setName("Mango Juice");
            mangoJuice.setDescription("Sweet and refreshing mango juice");
            mangoJuice.setPrice(BigDecimal.valueOf(280.0));
            mangoJuice.setAvailable(true);
            mangoJuice.setPreparationTime(5);
            mangoJuice.setCategory(beverages);
            mangoJuice.setImageUrl("/images/menu-items/mango-juice.jpg");
            menuItemRepository.save(mangoJuice);
        }

        if (menuItemRepository.findByName("Watermelon Juice").isEmpty()) {
            MenuItem watermelonJuice = new MenuItem();
            watermelonJuice.setName("Watermelon Juice");
            watermelonJuice.setDescription("Freshly squeezed watermelon juice");
            watermelonJuice.setPrice(BigDecimal.valueOf(280.0));
            watermelonJuice.setAvailable(true);
            watermelonJuice.setPreparationTime(5);
            watermelonJuice.setCategory(beverages);
            watermelonJuice.setImageUrl("/images/menu-items/watermelon-juice.jpg");
            menuItemRepository.save(watermelonJuice);
        }

        if (menuItemRepository.findByName("Hot Chocolate").isEmpty()) {
            MenuItem hotChocolate = new MenuItem();
            hotChocolate.setName("Hot Chocolate");
            hotChocolate.setDescription("Rich and creamy hot chocolate");
            hotChocolate.setPrice(BigDecimal.valueOf(280.0));
            hotChocolate.setAvailable(true);
            hotChocolate.setPreparationTime(5);
            hotChocolate.setCategory(beverages);
            hotChocolate.setImageUrl("/images/menu-items/hot-chocolate.jpg");
            menuItemRepository.save(hotChocolate);
        }

        if (menuItemRepository.findByName("Mint Lemonade").isEmpty()) {
            MenuItem mintLemonade = new MenuItem();
            mintLemonade.setName("Mint Lemonade");
            mintLemonade.setDescription("Refreshing lemonade with fresh mint");
            mintLemonade.setPrice(BigDecimal.valueOf(220.0));
            mintLemonade.setAvailable(true);
            mintLemonade.setPreparationTime(5);
            mintLemonade.setCategory(beverages);
            mintLemonade.setImageUrl("/images/menu-items/mint-lemonade.jpg");
            menuItemRepository.save(mintLemonade);
        }


        // Initialize Tables
        for (int i = 1; i <= 10; i++) {
            String tableNumber = "T" + i;
            if (tableRepository.findByTableNumber(tableNumber).isEmpty()) {
                TableEntity table = new TableEntity();
                table.setTableNumber(tableNumber);
                table.setCapacity(i <= 5 ? 4 : 6);
                table.setAvailable(true);
                table.setLocation(i <= 5 ? "Main Hall" : "Private Room");
                tableRepository.save(table);
            }
        }

        // Initialize Sample Customer
        if (userRepository.findByEmail("john.doe@example.com").isEmpty()) { // Check if customer user exists
            User customerUser = new User();
            customerUser.setEmail("john.doe@example.com");
            customerUser.setPassword(passwordEncoder.encode("password123"));
            customerUser.setFullName("John Doe");
            customerUser.setPhoneNumber("+1234567890");
            customerUser.setRole(Role.CUSTOMER);
            customerUser.setActive(true);
            userRepository.save(customerUser);

            Customer customer = new Customer();
            customer.setUser(customerUser); // Link to the User
            customer.setCustomerDisplayName("John Doe"); // Set customer-specific display name
            customer.setCustomerPhoneNumber("+1234567890"); // Set customer-specific phone number
            customer.setCustomerAddress("123 Main Street, City"); // Set customer-specific address
            customer.setLoyaltyPoints(100);
            customerRepository.save(customer);
        }
    }
}