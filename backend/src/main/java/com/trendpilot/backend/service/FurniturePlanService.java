package com.trendpilot.backend.service;

import com.trendpilot.backend.entity.FurniturePlanEntity;
import com.trendpilot.backend.entity.SavedFurnitureDesignEntity;
import com.trendpilot.backend.model.FurniturePlan;
import com.trendpilot.backend.model.FurniturePromptRequest;
import com.trendpilot.backend.model.SaveAssistantDesignRequest;
import com.trendpilot.backend.model.SavedFurnitureDesign;
import com.trendpilot.backend.repository.FurniturePlanRepository;
import com.trendpilot.backend.repository.SavedFurnitureDesignRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FurniturePlanService {
    private final FurniturePlanRepository repository;
    private final SavedFurnitureDesignRepository savedRepository;
    private final BlueprintPdfService blueprintPdfService;

    public FurniturePlanService(
            FurniturePlanRepository repository,
            SavedFurnitureDesignRepository savedRepository,
            BlueprintPdfService blueprintPdfService
    ) {
        this.repository = repository;
        this.savedRepository = savedRepository;
        this.blueprintPdfService = blueprintPdfService;
    }

    public List<FurniturePlan> plans() {
        if (repository.count() == 0) {
            seedTrendingPlans();
        }
        return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toModel).toList();
    }

    public FurniturePlan generatePlan(FurniturePromptRequest request) {
        String prompt = request.prompt().trim();
        String title = titleFromPrompt(prompt);
        double materialCost = request.localMaterialBudget() > 0 ? request.localMaterialBudget() : 1450;
        double laborHours = prompt.toLowerCase().contains("sofa") ? 18 : 10;
        double hourlyRate = request.hourlyRate() > 0 ? request.hourlyRate() : 120;
        double laborCost = laborHours * hourlyRate;
        double makingCost = materialCost + laborCost;
        double marginPercent = request.profitMarginPercent() > 0 ? request.profitMarginPercent() : 30;
        double sellingPrice = makingCost + (makingCost * marginPercent / 100.0);

        FurniturePlanEntity entity = new FurniturePlanEntity(
                title,
                "Generated from artisan prompt and modern urban furniture demand. The design keeps simple joinery so bamboo, cane, or light local wood can be used.",
                """
                        Bamboo/cane/wood frame: estimated Rs %.2f
                        Cane weaving or bamboo strips: estimated Rs %.2f
                        Natural polish, rope, nails, adhesive, finishing: estimated Rs %.2f
                        Tools: hand saw, drill, measuring tape, clamps, sandpaper
                        """.formatted(materialCost * 0.55, materialCost * 0.25, materialCost * 0.20),
                """
                        1. Draw the main frame to scale before cutting.
                        2. Keep primary length between 60cm and 90cm unless the prompt needs a larger furniture piece.
                        3. Cut two side frames and connect them with three cross supports.
                        4. Use cane weave or thin bamboo strips on the visible surface.
                        5. Sand all edges, then apply natural polish.
                        6. Test load strength before listing for sale.
                        Suggested measurement: 75cm width x 40cm depth x 45cm height. Adjust proportion to the furniture type.
                        """,
                "/api/craft/furniture-plans/placeholder/blueprint.pdf",
                money(materialCost),
                money(laborCost),
                money(makingCost),
                money(sellingPrice),
                money(sellingPrice - makingCost),
                "Keep Western Ghats craft identity through visible weave patterns, rounded cane edges, natural finish, and minimal plastic/metal hardware.",
                true
        );
        FurniturePlanEntity savedEntity = repository.save(entity);
        savedEntity.setBlueprintDownloadUrl("/api/craft/furniture-plans/" + savedEntity.getId() + "/blueprint.pdf");
        return toModel(repository.save(savedEntity));
    }

    public byte[] blueprintPdf(Long planId) {
        FurniturePlanEntity plan = repository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Furniture plan not found: " + planId));
        try {
            return blueprintPdfService.furniturePlanPdf(plan);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not build blueprint PDF", ex);
        }
    }

    public byte[] savedBlueprintPdf(Long savedId) {
        SavedFurnitureDesignEntity saved = savedRepository.findById(savedId)
                .orElseThrow(() -> new IllegalArgumentException("Saved design not found: " + savedId));
        try {
            return blueprintPdfService.savedDesignPdf(saved);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not build blueprint PDF", ex);
        }
    }

    public SavedFurnitureDesign saveFromAssistant(SaveAssistantDesignRequest request) {
        SavedFurnitureDesignEntity entity = new SavedFurnitureDesignEntity(request);
        return toSavedModel(savedRepository.save(entity));
    }

    public List<SavedFurnitureDesign> savedDesigns() {
        return savedRepository.findAllByOrderBySavedAtDesc().stream().map(this::toSavedModel).toList();
    }

    public SavedFurnitureDesign saveDesign(Long planId) {
        FurniturePlanEntity plan = repository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Furniture plan not found: " + planId));
        if (savedRepository.existsBySourcePlanId(planId)) {
            return savedRepository.findAllByOrderBySavedAtDesc().stream()
                    .filter(saved -> saved.getSourcePlanId().equals(planId))
                    .findFirst()
                    .map(this::toSavedModel)
                    .orElseThrow();
        }
        return toSavedModel(savedRepository.save(new SavedFurnitureDesignEntity(plan)));
    }

    public void deletePlan(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Furniture plan not found: " + id);
        }
        repository.deleteById(id);
    }

    public void deleteSavedDesign(Long id) {
        if (!savedRepository.existsById(id)) {
            throw new IllegalArgumentException("Saved design not found: " + id);
        }
        savedRepository.deleteById(id);
    }

    private void seedTrendingPlans() {
        repository.save(new FurniturePlanEntity(
                "Bamboo Laptop Table",
                "Compact work-from-home furniture is trending in urban markets and can be made with bamboo strips instead of plywood.",
                "Bamboo poles Rs 500; cane strips Rs 220; natural polish Rs 120; screws/rope Rs 80; sandpaper Rs 30.",
                "Top: 60cm x 35cm. Height: 25cm. Use two foldable side supports, three cross braces, and woven top strips spaced 1.5cm apart.",
                "https://example.com/blueprints/bamboo-laptop-table.pdf",
                950, 720, 1670, 2300, 630,
                "Add a handwoven edge border so it feels traditional, not factory-made.",
                false
        ));
        repository.save(new FurniturePlanEntity(
                "Cane Accent Chair",
                "Accent chairs with natural materials are popular in cafes, homestays, and apartment interiors.",
                "Cane bundles Rs 900; simple wood/bamboo frame Rs 1100; polish Rs 180; binding rope Rs 120.",
                "Seat: 45cm x 45cm. Back height: 80cm. Use curved arm supports, square seat frame, and cane weave on seat and back.",
                "https://example.com/blueprints/cane-accent-chair.pdf",
                2300, 1800, 4100, 5600, 1500,
                "Use traditional cane weaving on the backrest with a modern slim frame.",
                false
        ));
        repository.save(new FurniturePlanEntity(
                "Bamboo Wall Shelf",
                "Wall-mounted storage is trending for small urban homes and needs less material than large furniture.",
                "Bamboo boards/strips Rs 650; rope brackets Rs 100; polish Rs 90; wall hooks Rs 120.",
                "Three shelves: 55cm x 18cm each. Vertical gap: 24cm. Use two rope side supports and bamboo back braces.",
                "https://example.com/blueprints/bamboo-wall-shelf.pdf",
                960, 600, 1560, 2200, 640,
                "Keep exposed knots and natural bamboo grain as the design identity.",
                false
        ));
    }

    private FurniturePlan toModel(FurniturePlanEntity entity) {
        String pdfUrl = "/api/craft/furniture-plans/" + entity.getId() + "/blueprint.pdf";
        return new FurniturePlan(
                entity.getId(), entity.getTitle(), entity.getTrendReason(), entity.getMaterialRequirement(),
                entity.getBlueprint(), pdfUrl, entity.getMaterialCost(), entity.getLaborCost(),
                entity.getMakingCost(), entity.getSuggestedSellingPrice(), entity.getExpectedProfit(),
                entity.getTraditionalAestheticNotes(), entity.isAiGenerated(), entity.getCreatedAt()
        );
    }

    private SavedFurnitureDesign toSavedModel(SavedFurnitureDesignEntity entity) {
        String pdfUrl = "/api/craft/saved-designs/" + entity.getId() + "/blueprint.pdf";
        return new SavedFurnitureDesign(
                entity.getId(), entity.getSourcePlanId(), entity.getTitle(), entity.getTrendReason(),
                entity.getMaterialRequirement(), entity.getBlueprint(), pdfUrl,
                entity.getMaterialCost(), entity.getMakingCost(), entity.getSuggestedSellingPrice(),
                entity.getExpectedProfit(), entity.getTraditionalAestheticNotes(), entity.getSavedAt()
        );
    }

    private String titleFromPrompt(String prompt) {
        String cleaned = prompt.replaceAll("[^A-Za-z0-9 ]", " ").trim();
        if (cleaned.isBlank()) {
            return "Modern Bamboo Furniture";
        }
        return cleaned.length() > 36 ? cleaned.substring(0, 36).trim() : cleaned;
    }

    private double money(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
