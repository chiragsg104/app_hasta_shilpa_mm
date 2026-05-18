package com.trendpilot.backend.config;

import com.trendpilot.backend.entity.TrendEntity;
import com.trendpilot.backend.repository.TrendRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TrendSeeder implements CommandLineRunner {
    private final TrendRepository repository;

    public TrendSeeder(TrendRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.save(new TrendEntity("agentic-ai", "Agentic AI Workflows", "AI",
                "Assistants that plan, call tools, and complete multi-step tasks are moving from demos into daily work.",
                94, "Now to 12 months", "Build assistants around narrow, repeatable workflows with clear human approval points."));
        repository.save(new TrendEntity("ai-search", "Answer Engine Optimization", "Marketing",
                "Search behavior is shifting toward generated answers, making structured expertise and citations more valuable.",
                88, "Now to 18 months", "Publish concise guides, comparison pages, schema metadata, and source-backed content."));
        repository.save(new TrendEntity("social-commerce", "Creator-Led Social Commerce", "Business",
                "Short video, live demos, and creator storefronts are becoming major discovery channels for niche products.",
                86, "Now to 12 months", "Package products around story, proof, and repeatable creator-friendly demo formats."));
        repository.save(new TrendEntity("sustainable-craft", "Sustainable Handmade Goods", "Sustainability",
                "Buyers are rewarding transparent materials, repairability, local sourcing, and durable small-batch production.",
                82, "Now to 24 months", "Show material provenance, care instructions, and the maker process as product value."));
        repository.save(new TrendEntity("spatial-product", "Spatial Product Previews", "Design",
                "AR and 3D previews are helping customers inspect products before buying, especially for decor and fashion.",
                76, "6 to 24 months", "Add 3D, try-on, or room-preview assets for your highest-margin products first."));
        repository.save(new TrendEntity("personal-ai-learning", "Personal AI Learning Coaches", "Education",
                "Learners expect adaptive plans, quick feedback, and practice loops tailored to their goals.",
                79, "Now to 18 months", "Turn expertise into guided lesson paths with quizzes and reflective prompts."));
    }
}
