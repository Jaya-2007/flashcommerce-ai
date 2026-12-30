package com.commerce.service;

import com.commerce.model.Product;
import com.commerce.model.Review;
import com.commerce.repository.ProductRepository;
import com.commerce.repository.ReviewRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepo;
    private final ReviewRepository reviewRepo;

    public DataSeeder(ProductRepository productRepo, ReviewRepository reviewRepo) {
        this.productRepo = productRepo;
        this.reviewRepo = reviewRepo;
    }

    @Override
    public void run(String... args) {
        if (productRepo.count() == 0) {
            // --- 5 FLASH SALE PRODUCTS (Low Stock: 5 or 10) ---
            Product p1 = productRepo.save(new Product("Sony WH-1000XM5 Headphones", "Electronics", 24999, 10, true, "noise cancelling, wireless, audio, bass, travel"));
            Product p2 = productRepo.save(new Product("Asics Gel-Kayano 30 Running Shoes", "Footwear", 2899, 10, true, "running, flat feet, arch support, cushioning"));
            Product p3 = productRepo.save(new Product("Apple MacBook Air M3", "Electronics", 99999, 5, true, "laptop, coding, lightweight, battery, student"));
            Product p4 = productRepo.save(new Product("OnePlus 12R 5G (16GB RAM)", "Electronics", 39999, 5, true, "smartphone, gaming, fast charging, amoled, 5g"));
            Product p5 = productRepo.save(new Product("Samsung 55-inch Crystal 4K TV", "Electronics", 42999, 10, true, "smart tv, 4k, uhd, home theatre, movies"));

            // --- 15 REGULAR PRODUCTS ---
            Product p6 = productRepo.save(new Product("Wildcraft 45L Trekking Backpack", "Bags", 1899, 40, false, "travel, waterproof, laptop sleeve, durable, hiking"));
            Product p7 = productRepo.save(new Product("boAt Airdopes 141 ANC TWS", "Electronics", 1499, 80, false, "earbuds, budget, bass, bluetooth, workout"));
            Product p8 = productRepo.save(new Product("Nike Pegasus 40 Road Running", "Footwear", 7499, 25, false, "running, marathon, breathable, cushioning, gym"));
            Product p9 = productRepo.save(new Product("Milton Thermosteel 1L Flask", "Home & Kitchen", 899, 100, false, "water bottle, hot and cold, stainless steel, office"));
            Product p10 = productRepo.save(new Product("Prestige Iris Plus 750W Mixer Grinder", "Home & Kitchen", 3199, 35, false, "kitchen, mixer, cooking, durable, appliances"));
            Product p11 = productRepo.save(new Product("Woodland Leather Casual Boots", "Footwear", 3999, 20, false, "leather, boots, rugged, outdoor, waterproof"));
            Product p12 = productRepo.save(new Product("Logitech MX Master 3S Mouse", "Electronics", 8995, 30, false, "mouse, ergonomic, coding, silent clicks, wireless"));
            Product p13 = productRepo.save(new Product("Puma Dry-Fit Training T-Shirt", "Apparel", 999, 60, false, "gym, breathable, workout, sports, lightweight"));
            Product p14 = productRepo.save(new Product("Fabindia Cotton Kurta", "Apparel", 1599, 45, false, "ethnic, cotton, festive, breathable, summer"));
            Product p15 = productRepo.save(new Product("Noise ColorFit Pro 5 Smartwatch", "Electronics", 3499, 50, false, "smartwatch, fitness, amoled, bluetooth calling"));
            Product p16 = productRepo.save(new Product("American Tourister Cabin Trolley", "Bags", 3299, 22, false, "luggage, hard shell, travel, tsa lock, wheels"));
            Product p17 = productRepo.save(new Product("Philips Air Fryer HD9200", "Home & Kitchen", 6499, 18, false, "air fryer, healthy cooking, oil free, kitchen"));
            Product p18 = productRepo.save(new Product("Keychron K2 Mechanical Keyboard", "Electronics", 7999, 15, false, "keyboard, mechanical, coding, wireless, rgb"));
            Product p19 = productRepo.save(new Product("Decathlon Domyos Yoga Mat 8mm", "Fitness", 799, 70, false, "yoga, non slip, thick cushion, home workout"));
            Product p20 = productRepo.save(new Product("Levi's 511 Slim Fit Jeans", "Apparel", 2499, 55, false, "denim, slim fit, stretchable, casual, everyday"));

            // --- 40 DETAILED CUSTOMER REVIEWS (2 per product) ---
            reviewRepo.saveAll(List.of(
                new Review(p1.getId(), "Aarav", 5, "Best active noise cancellation for flights and metro commutes. Slight con: earcups get warm after 3 hours."),
                new Review(p1.getId(), "Sneha", 4, "Crisp audio and 30-hour battery life are awesome. Pricey without a bank discount and doesn't fold completely flat."),

                new Review(p2.getId(), "Rohan", 5, "Amazing arch support for flat feet! Ran a 10K in Hyderabad with zero heel pain. Con: laces are a bit short."),
                new Review(p2.getId(), "Divya", 4, "Very comfortable cushioning under 3000. Runs half a size small, so definitely order one size up."),

                new Review(p3.getId(), "Karthik", 5, "Blazing fast for Java compilation and Docker, all-day battery life. Only downside is limited ports—carry a dongle."),
                new Review(p3.getId(), "Ananya", 5, "Super lightweight and silent since there's no fan. Base 256GB storage fills up quickly if you store videos."),

                new Review(p4.getId(), "Vikram", 5, "100W fast charging goes 0 to 100% in 25 minutes and gaming stays cool. Camera struggles slightly in very low light."),
                new Review(p4.getId(), "Meera", 4, "Butter-smooth 120Hz AMOLED display and clean OxygenOS. No wireless charging at this price point."),

                new Review(p5.getId(), "Suresh", 5, "Colors are vibrant and 4K upscaling makes IPL matches look sharp. Built-in speakers lack deep bass, get a soundbar."),
                new Review(p5.getId(), "Priya", 4, "Slim bezel-less design looks premium on the wall. Tizen OS gets slightly laggy when switching between OTT apps."),

                new Review(p6.getId(), "Rahul", 5, "Survived a 4-day trek in Coorg with heavy rain thanks to the rain cover. Side bottle pockets could be deeper."),
                new Review(p6.getId(), "Neha", 4, "Plenty of compartments and strong zippers. A bit bulky to carry on crowded office buses."),

                new Review(p7.getId(), "Siddharth", 4, "Punchy bass and decent ANC for the price. Mic quality drops noticeably when taking calls in traffic."),
                new Review(p7.getId(), "Pooja", 4, "Battery lasts almost a full week of gym sessions. Glossy charging case scratches easily in a pocket."),

                new Review(p8.getId(), "Arjun", 5, "Great energy return for daily 5K runs and breathable mesh. Outsole wears down faster on rough asphalt roads."),
                new Review(p8.getId(), "Kavya", 4, "Snug midfoot lockdown and reliable cushioning. Not ideal for very wide feet."),

                new Review(p9.getId(), "Manoj", 5, "Keeps coffee piping hot for 12+ hours at the office and zero leakage. Cap threads need careful aligning."),
                new Review(p9.getId(), "Ritu", 4, "Sturdy stainless steel body and easy to carry. Narrow mouth makes scrubbing the bottom slightly tricky."),

                new Review(p10.getId(), "Lakshmi", 5, "Grinds dosa batter and dry spices smoothly without heating up. Motor is quite loud on speed 3."),
                new Review(p10.getId(), "Deepak", 4, "Strong suction feet keep it steady on granite counters. Plastic coupler on the small jar feels slightly fragile."),

                new Review(p11.getId(), "Harish", 5, "Built like a tank and gives great grip on rocky trails. Takes about 2 weeks to break in before they feel soft."),
                new Review(p11.getId(), "Nikhil", 4, "Classic rugged look that pairs well with jeans. Quite heavy compared to regular sneakers."),

                new Review(p12.getId(), "Aditi", 5, "MagSpeed scroll wheel and silent clicks are a blessing for long coding sessions. Soft rubber coating attracts dust."),
                new Review(p12.getId(), "Varun", 5, "Seamless switching between my work Mac and personal Windows PC. Slightly large for people with smaller hands."),

                new Review(p13.getId(), "Kiran", 4, "Sweat-wicking fabric dries super fast after cardio. Sizing runs slightly athletic/tight around the shoulders."),
                new Review(p13.getId(), "Tanvi", 5, "Soft, lightweight, and keeps its color after multiple machine washes. Prints might peel if ironed directly."),

                new Review(p14.getId(), "Swati", 5, "Pure breathable cotton—perfect for Hyderabad summers and festive mornings. Needs starching to stay crisp."),
                new Review(p14.getId(), "Amit", 4, "Elegant stitching and vibrant shade. Slight color bleed during the very first hand wash."),

                new Review(p15.getId(), "Gaurav", 4, "Bright AMOLED display readable in direct sunlight and accurate step tracking. Bluetooth calling drains battery in 2 days."),
                new Review(p15.getId(), "Shreya", 4, "Responsive UI and lots of watch faces. Sleep tracking occasionally counts reading in bed as sleep."),

                new Review(p16.getId(), "Rajesh", 5, "Smooth 360-degree spinner wheels and sturdy TSA lock. Glossy outer shell shows airport baggage scuffs."),
                new Review(p16.getId(), "Ishita", 4, "Fits easily in domestic flight overhead bins with smart inner straps. Handle has a slight wobble when fully extended."),

                new Review(p17.getId(), "Sunita", 5, "Makes crispy samosas and fries with barely a teaspoon of oil. Basket capacity is best for 2-3 people, not large families."),
                new Review(p17.getId(), "Vivek", 4, "Heats up quickly and very easy to clean. Analog dial timer lacks exact minute precision."),

                new Review(p18.getId(), "Rishabh", 5, "Tactile brown switches feel amazing for typing and Mac/Windows toggle is super handy. Quite thick—a wrist rest helps."),
                new Review(p18.getId(), "Nandini", 4, "Compact 75% layout saves desk space and great RGB backlight. Keycaps get shiny after a few months of heavy use."),

                new Review(p19.getId(), "Meghna", 5, "8mm thickness really protects knees during lunges and zero slipping on tile floors. Comes with a handy carry strap."),
                new Review(p19.getId(), "Sanjay", 4, "Good durability for daily home workouts. Slight rubber odor on day one that fades after airing out."),

                new Review(p20.getId(), "Tarun", 5, "Great stretchable denim that stays comfortable all day without bagging at the knees. Length is slightly long for shorter heights."),
                new Review(p20.getId(), "Bhavna", 4, "True slim fit and classic dark indigo wash. Front pockets are slightly shallow for large phones.")
            ));

            System.out.println("✅ Seeded 20 flash-sale/regular products and 40 reviews into MySQL!");
        }
    }
}