package com.trendpilot.backend.controller;

import com.trendpilot.backend.model.CraftDashboardResponse;
import com.trendpilot.backend.model.CreateListingRequest;
import com.trendpilot.backend.model.CreateMaterialBatchRequest;
import com.trendpilot.backend.model.DesignItem;
import com.trendpilot.backend.model.FurniturePlan;
import com.trendpilot.backend.model.FurniturePromptRequest;
import com.trendpilot.backend.model.MarketplaceListing;
import com.trendpilot.backend.model.MaterialBatch;
import com.trendpilot.backend.model.PriceSuggestionRequest;
import com.trendpilot.backend.model.PriceSuggestionResponse;
import com.trendpilot.backend.model.SaveAssistantDesignRequest;
import com.trendpilot.backend.model.SavedFurnitureDesign;
import com.trendpilot.backend.service.CraftService;
import com.trendpilot.backend.service.FurniturePlanService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/craft")
public class CraftController {
    private final CraftService craftService;
    private final FurniturePlanService furniturePlanService;

    public CraftController(CraftService craftService, FurniturePlanService furniturePlanService) {
        this.craftService = craftService;
        this.furniturePlanService = furniturePlanService;
    }

    @GetMapping("/dashboard")
    public CraftDashboardResponse dashboard() {
        return craftService.dashboard();
    }

    @GetMapping("/designs")
    public List<DesignItem> designs() {
        return craftService.designs();
    }

    @GetMapping("/furniture-plans")
    public List<FurniturePlan> furniturePlans() {
        return furniturePlanService.plans();
    }

    @PostMapping("/furniture-plans")
    @ResponseStatus(HttpStatus.CREATED)
    public FurniturePlan generateFurniturePlan(@Valid @RequestBody FurniturePromptRequest request) {
        return furniturePlanService.generatePlan(request);
    }

    @DeleteMapping("/furniture-plans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFurniturePlan(@PathVariable Long id) {
        furniturePlanService.deletePlan(id);
    }

    @GetMapping("/saved-designs")
    public List<SavedFurnitureDesign> savedDesigns() {
        return furniturePlanService.savedDesigns();
    }

    @PostMapping("/saved-designs/{planId}")
    @ResponseStatus(HttpStatus.CREATED)
    public SavedFurnitureDesign saveDesign(@PathVariable Long planId) {
        return furniturePlanService.saveDesign(planId);
    }

    @DeleteMapping("/saved-designs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSavedDesign(@PathVariable Long id) {
        furniturePlanService.deleteSavedDesign(id);
    }

    @PostMapping("/saved-designs/from-assistant")
    @ResponseStatus(HttpStatus.CREATED)
    public SavedFurnitureDesign saveFromAssistant(@Valid @RequestBody SaveAssistantDesignRequest request) {
        return furniturePlanService.saveFromAssistant(request);
    }

    @GetMapping(value = "/furniture-plans/{id}/blueprint.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> furnitureBlueprintPdf(@PathVariable Long id) {
        byte[] pdf = furniturePlanService.blueprintPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=hasta-blueprint-plan-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping(value = "/saved-designs/{id}/blueprint.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> savedBlueprintPdf(@PathVariable Long id) {
        byte[] pdf = furniturePlanService.savedBlueprintPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=hasta-saved-design-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/materials")
    public List<MaterialBatch> materials() {
        return craftService.materialBatches();
    }

    @PostMapping("/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialBatch createMaterialBatch(@Valid @RequestBody CreateMaterialBatchRequest request) {
        return craftService.createMaterialBatch(request);
    }

    @GetMapping("/marketplace")
    public List<MarketplaceListing> listings() {
        return craftService.listings();
    }

    @PostMapping("/marketplace")
    @ResponseStatus(HttpStatus.CREATED)
    public MarketplaceListing createListing(@Valid @RequestBody CreateListingRequest request) {
        return craftService.createListing(request);
    }

    @DeleteMapping("/marketplace/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteListing(@PathVariable Long id) {
        craftService.deleteListing(id);
    }

    @PostMapping("/price-suggestion")
    public PriceSuggestionResponse priceSuggestion(@Valid @RequestBody PriceSuggestionRequest request) {
        return craftService.suggestPrice(request);
    }
}
