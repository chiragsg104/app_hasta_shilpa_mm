package com.trendpilot.backend.config;

import com.trendpilot.backend.entity.DesignEntity;
import com.trendpilot.backend.repository.DesignRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CraftSeeder implements CommandLineRunner {
    private final DesignRepository repository;

    public CraftSeeder(DesignRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.save(new DesignEntity(
                "bamboo-laptop-stand",
                "Foldable Bamboo Laptop Stand",
                "Work Desk",
                "A light urban desk accessory using split bamboo ribs and a simple hinge support.",
                "30cm x 24cm top, 15cm rear lift",
                "Medium",
                96,
                "Cut two 30cm side rails, four 24cm cross strips, and keep a 15 degree rear support angle.",
                "https://images.unsplash.com/photo-1516321318423-f06f85e504b3",
                "https://example.com/blueprints/bamboo-laptop-stand.pdf"
        ));
        repository.save(new DesignEntity(
                "woven-lamp-shade",
                "Modern Cane Lamp Shade",
                "Home Decor",
                "A cylindrical woven shade for apartments, cafes, and boutique homestays.",
                "22cm diameter x 28cm height",
                "Hard",
                91,
                "Use two circular cane rings, 22cm diameter, with 28cm vertical ribs at 3cm spacing.",
                "https://images.unsplash.com/photo-1507473885765-e6ed057f782c",
                "https://example.com/blueprints/modern-cane-lamp-shade.pdf"
        ));
        repository.save(new DesignEntity(
                "wall-planter-set",
                "Bamboo Wall Planter Set",
                "Urban Garden",
                "A set of three half-cut bamboo planters for balcony and indoor herb gardens.",
                "40cm, 32cm, 24cm staggered tubes",
                "Easy",
                87,
                "Sand the inner channel, drill two 6mm drain holes, and place rope knots 5cm from each end.",
                "https://images.unsplash.com/photo-1466692476868-aef1dfb1e735",
                "https://example.com/blueprints/bamboo-wall-planter-set.pdf"
        ));
    }
}
