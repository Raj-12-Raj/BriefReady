
package com.briefready.backend.service;

import com.briefready.backend.model.AnalysisRequest;
import com.briefready.backend.model.AnalysisResponse;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class AnalysisService {

    private static final String[] VAGUE_PHRASES = {
        // General quality and design descriptions
        "modern", "user-friendly", "user friendly", "easy to use",
        "easy", "simple", "best", "good", "attractive",
        "professional", "professional design", "visually appealing",
        "beautiful", "elegant", "clean design",

        // Performance and reliability descriptions
        "fast", "quick", "high performance", "smooth experience",
        "smooth", "seamless", "efficient", "reliable", "robust",
        "stable", "responsive", "scalable", "intuitive",

        // Security and flexibility descriptions
        "secure", "safe", "flexible", "maintainable",

        // Cost and schedule descriptions
        "affordable", "cheap", "low cost", "cost-effective",
        "soon", "as soon as possible", "quick delivery",
        "high quality", "excellent"
    };

    public AnalysisResponse analyze(AnalysisRequest request) {

        String original = request.getProjectDescription().trim();

        AnalysisResponse response = new AnalysisResponse();

        List<String> confirmed = new ArrayList<>();
        List<String> unclear = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<String> deliverables = new ArrayList<>();
        List<String> questions = new ArrayList<>();
        List<String> scopeRisks = new ArrayList<>();

        response.setOriginalRequest(original);

        // Split request into individual statements
        String[] statements = original.split("(?<=[.!?])\\s+|\\n+");

        // Analyse each statement
        for (String statement : statements) {

            String text = statement.trim();

            if (text.isEmpty()) {
                continue;
            }

            String specificText = text;
            List<String> detectedVagueTerms = new ArrayList<>();

            // Find vague phrases and remove them from a copy of the statement.
            for (String phrase : VAGUE_PHRASES) {

                Pattern pattern = Pattern.compile(
                    "\\b" + Pattern.quote(phrase) + "\\b",
                    Pattern.CASE_INSENSITIVE
                );

                if (pattern.matcher(text).find()) {
                    detectedVagueTerms.add(phrase);
                    specificText = pattern.matcher(specificText).replaceAll("");
                }
            }

            if (detectedVagueTerms.isEmpty()) {

                confirmed.add(text);

            } else {

                // Clean up leftover punctuation and common connecting words.
                specificText = specificText
                    .replaceAll("(?i)\\b(and|or)\\b", " ")
                    .replaceAll("\\s+", " ")
                    .replaceAll("\\s+([,.!?])", "$1")
                    .replaceAll("([,.!?])\\s*([,.!?])+", "$1")
                    .trim();

                // Only retain a confirmed part when meaningful detail remains.
                specificText = specificText.replaceAll(
                    "(?i)^(I want|I need|we want|we need)\\s+",
                    ""
                );

                specificText = specificText.replaceAll(
                    "(?i)\\ba\\s+([aeiou])",
                    "an $1"
                );

                // Remove sentence scaffolding left behind when all descriptive
                // words were vague (for example, "The website should be.").
                specificText = specificText.replaceAll(
                    "(?i)^(the website|website|the app|app)\\s+(should|must)\\s+be\\.?$",
                    ""
                ).trim();

                if (specificText.matches("(?i).*(website|web site|app|application|software|platform|system|business|customer|product|cart|purchase|browse).*")
                    && !specificText.isBlank()) {
                    confirmed.add(
                        specificText.substring(0, 1).toUpperCase()
                        + specificText.substring(1)
                    );
                }

                // Keep the vague terms separate from the specific requirement.
                for (String phrase : detectedVagueTerms) {
                    unclear.add(
                        "Vague expression: \"" + phrase
                        + "\" in the original statement: " + text
                    );

                    questions.add(
                        "What specifically do you mean by '"
                        + phrase + "'?"
                    );
                }
            }
        }

        // Check missing project information
        String lower = original.toLowerCase();

        if (!containsAny(lower, "budget", "cost", "price", "₹", "inr", "rupees")) {
            missing.add("Project budget has not been specified.");
            questions.add("What is your estimated project budget?");
        }

        if (!containsAny(lower, "deadline", "timeline", "by ", "within", "date", "weeks", "months")) {
            missing.add("Project timeline has not been specified.");
            questions.add("When do you expect the project to be completed?");
        }

        // Validate whether the stated timeline is specific enough to plan.
        boolean hasTimeline = containsAny(
            lower, "deadline", "timeline", "by ", "within", "date",
            "week", "weeks", "month", "months", "day", "days"
        );

        boolean hasVagueTimeline = containsAny(
            lower, "soon", "asap", "as soon as possible",
            "urgent", "whenever possible"
        );

        boolean hasSpecificDuration = Pattern.compile(
            "\\b\\d+\\s*(day|days|week|weeks|month|months)\\b",
            Pattern.CASE_INSENSITIVE
        ).matcher(original).find();

        boolean hasSpecificDate = Pattern.compile(
            "\\b(?:by|before|on)\\s+\\d{1,2}(?:st|nd|rd|th)?\\s+" +
            "(?:jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|" +
            "jul(?:y)?|aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)" +
            "(?:\\s+\\d{4})?\\b",
            Pattern.CASE_INSENSITIVE
        ).matcher(original).find();

        if (hasVagueTimeline) {
            scopeRisks.add("The project timeline uses vague wording and cannot yet be scheduled reliably.");
            questions.add("Can you provide a specific delivery date or duration instead of a general phrase such as 'soon'?");
        } else if (hasTimeline && !hasSpecificDuration && !hasSpecificDate) {
            scopeRisks.add("A timeline is mentioned, but no measurable duration or calendar date is provided.");
            questions.add("What exact date or number of days, weeks or months should the project take?");
        }

        if (hasSpecificDuration && containsAny(lower, "complex", "multiple platforms", "integration", "integrations", "large-scale")
                && !containsAny(lower, "milestone", "phase", "phases", "staged delivery", "sprint")) {
            scopeRisks.add("The request describes a potentially complex project but does not define milestones or delivery phases.");
            questions.add("Can the project be divided into milestones, with a target date for each phase?");
        }

        if (!containsAny(lower, "design", "layout", "theme", "colour", "color", "style", "interface", "blue", "white", "black", "red", "green", "font")) {
            missing.add("Design preferences have not been specified.");
            questions.add("Do you have any preferred design, layout or reference websites?");
        }

        if (!containsAny(lower, "user", "customer", "admin", "client", "visitor")) {
            missing.add("Target users have not been identified.");
            questions.add("Who will be the primary users of this project?");
        }

        if (!containsAny(lower, "feature", "function", "requirement", "should", "must", "allow", "enable")) {
            missing.add("Detailed functional requirements are not specified.");
            questions.add("What are the main features and functionalities you expect?");
        }

        // Detect common scope gaps and potential project risks.
        boolean ecommerceProject = containsAny(
            lower, "e-commerce", "ecommerce", "online store", "shopping cart",
            "add items to their cart", "add to cart"
        );

        if (ecommerceProject) {
            if (!containsAny(lower, "payment gateway", "online payment", "card payment",
                    "upi", "razorpay", "stripe", "paypal", "cash on delivery", "cod")) {
                scopeRisks.add("Payment method or payment gateway is not defined for the e-commerce project.");
                questions.add("Which payment methods should customers be able to use (for example, UPI, cards or cash on delivery)?");
            }

            if (!containsAny(lower, "shipping method", "shipping provider", "courier", "dispatch",
                    "delivery locations", "delivery areas", "delivery zones", "shipping options",
                    "delivery partner", "pickup")) {
                scopeRisks.add("Shipping methods, delivery coverage and fulfilment arrangements are not defined.");
                questions.add("Which shipping methods or delivery partners should be used, and which locations should be supported?");
            }

            if (!containsAny(lower, "return", "refund", "exchange", "cancellation")) {
                scopeRisks.add("Return, refund and cancellation policies are not defined.");
                questions.add("What return, refund and order-cancellation rules should apply?");
            }

            if (!containsAny(lower, "stock tracking", "track stock", "stock levels", "stock level",
                    "out of stock", "low stock", "stock alerts", "inventory tracking",
                    "inventory levels", "track inventory", "stock quantity", "stock quantities")) {
                scopeRisks.add("Inventory tracking and out-of-stock handling are not defined.");
                questions.add("How should stock levels be tracked, and what should happen when a product is out of stock?");
            }

            if (!containsAny(lower, "payment failure", "failed payment",
                    "payment retry", "transaction failure", "payment status",
                    "pending payment", "payment confirmation")) {
                scopeRisks.add("Payment failure and transaction-status handling are not defined.");
                questions.add("What should happen when a payment fails or a transaction remains pending?");
            }
        }

        if (containsAny(lower, "login", "log in", "sign in", "authentication", "account")) {
            if (!containsAny(lower, "password", "otp", "two-factor", "2fa", "social login",
                    "google sign-in", "email verification")) {
                scopeRisks.add("Authentication method is not specified.");
                questions.add("How should users sign in: password, OTP, social login or another method?");
            }
        }

        if (containsAny(lower, "admin panel", "administrator", "admin dashboard", "admin")) {

            boolean adminTasksSpecified =
                containsAny(lower, "manage", "add", "edit", "delete", "update", "approve", "view")
                && containsAny(lower, "student", "teacher", "account", "record", "order",
                               "product", "schedule", "inventory", "user", "content");

            boolean accessRulesSpecified = containsAny(
                lower, "permission", "role-based", "access control",
                "admin role", "different roles", "access rights"
            );

            if (!adminTasksSpecified) {
                scopeRisks.add("Administrator tasks are not clearly defined.");
                questions.add("Which records and actions should administrators be able to manage?");
            } else if (!accessRulesSpecified) {
                scopeRisks.add("Administrator tasks are listed, but role-based access permissions are not specified.");
                questions.add("Should administrators have different permission levels, and which actions should each role be allowed to perform?");
            }
        }

        // Student and education systems commonly handle sensitive personal records.
        boolean studentSystem = containsAny(
            lower, "student management", "student records", "college management",
            "school management", "student information system"
        );

        if (studentSystem) {
            if (!containsAny(lower, "backup", "backups", "data recovery", "restore")) {
                scopeRisks.add("Database backup and recovery requirements are not specified for the student system.");
                questions.add("How frequently should student data be backed up, and how should it be restored after data loss?");
            }

            if (!containsAny(lower, "data privacy", "privacy policy", "data protection",
                    "encryption", "confidentiality", "personal data security")) {
                scopeRisks.add("Data privacy and protection requirements for student records are not specified.");
                questions.add("What privacy and security controls are required to protect student and staff records?");
            }
        }

        // Generate deliverables
        deliverables.add("Structured project requirement document");
        deliverables.add("Confirmed and unclear requirements list");
        deliverables.add("Project information gap report");
        deliverables.add("Client clarification question list");

        // Calculate a simple project completeness score.
        // Each missing information category reduces the score by 15 points.
        // Each unclear expression reduces it by 5 points.
        int completenessScore = 100
            - (missing.size() * 15)
            - (unclear.size() * 5)
            - (scopeRisks.size() * 5);

        completenessScore = Math.max(0, Math.min(100, completenessScore));

        String completenessLevel;

        if (completenessScore >= 80) {
            completenessLevel = "High";
        } else if (completenessScore >= 50) {
            completenessLevel = "Moderate";
        } else {
            completenessLevel = "Low";
        }

        response.setCompletenessScore(completenessScore);
        response.setScopeRisks(scopeRisks);
        response.setCompletenessLevel(completenessLevel);

        // Populate response
        response.setConfirmedRequirements(confirmed);
        response.setUnclearRequirements(unclear);
        response.setMissingInformation(missing);
        response.setDeliverables(deliverables);
        response.setClarificationQuestions(questions);

        return response;
    }

    private boolean containsAny(String text, String... keywords) {

        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }

        return false;
    }
}
