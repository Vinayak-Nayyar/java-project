package com.nexus.placement.ats;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic, offline ATS (Applicant Tracking System) resume scorer.
 * It needs no API key and no network, so it is the default analysis path.
 * Score out of 100:
 *   keyword match 40, section completeness 20, contact details 10,
 *   impact language (action verbs + numbers) 15, length and readability 15.
 * Every point is traceable to a rule listed in the returned breakdown.
 */
public final class AtsAnalyzer {

    /** Canonical skill name -> alternative spellings found in resumes and job posts. */
    private static final Map<String, List<String>> SKILLS = new LinkedHashMap<>();

    static {
        add("Java", "java");
        add("Python", "python");
        add("JavaScript", "javascript", "js", "ecmascript");
        add("TypeScript", "typescript");
        add("C++", "c++", "cpp");
        add("C", "c language", "c programming");
        add("C#", "c#", "csharp");
        add("Go", "golang");
        add("Kotlin", "kotlin");
        add("Swift", "swift");
        add("PHP", "php");
        add("Ruby", "ruby");
        add("Rust", "rust");
        add("R", "r programming", "rstudio");
        add("SQL", "sql");
        add("MySQL", "mysql");
        add("PostgreSQL", "postgresql", "postgres");
        add("MongoDB", "mongodb", "mongo");
        add("Oracle", "oracle");
        add("Redis", "redis");
        add("Spring Boot", "spring boot", "springboot");
        add("Spring", "spring framework", "spring mvc");
        add("Hibernate", "hibernate");
        add("JDBC", "jdbc");
        add("Maven", "maven");
        add("Gradle", "gradle");
        add("JUnit", "junit");
        add("REST API", "rest api", "restful", "rest apis", "rest services");
        add("Microservices", "microservices", "microservice");
        add("React", "react", "reactjs", "react.js");
        add("Angular", "angular");
        add("Vue", "vue", "vue.js");
        add("Node.js", "node.js", "nodejs", "node js");
        add("Express", "express.js", "expressjs");
        add("HTML", "html", "html5");
        add("CSS", "css", "css3");
        add("Bootstrap", "bootstrap");
        add("Tailwind", "tailwind");
        add("Django", "django");
        add("Flask", "flask");
        add("FastAPI", "fastapi");
        add("Git", "git");
        add("GitHub", "github");
        add("Docker", "docker");
        add("Kubernetes", "kubernetes", "k8s");
        add("AWS", "aws", "amazon web services");
        add("Azure", "azure");
        add("GCP", "gcp", "google cloud");
        add("Linux", "linux", "unix");
        add("CI/CD", "ci/cd", "cicd", "jenkins", "github actions");
        add("Machine Learning", "machine learning", "ml");
        add("Deep Learning", "deep learning");
        add("Artificial Intelligence", "artificial intelligence", "ai");
        add("NLP", "nlp", "natural language processing");
        add("Computer Vision", "computer vision", "opencv");
        add("TensorFlow", "tensorflow");
        add("PyTorch", "pytorch");
        add("Scikit-learn", "scikit-learn", "sklearn");
        add("Pandas", "pandas");
        add("NumPy", "numpy");
        add("Data Analysis", "data analysis", "data analytics");
        add("Data Visualization", "data visualization", "tableau", "power bi", "matplotlib");
        add("Excel", "excel");
        add("Statistics", "statistics");
        add("Data Structures", "data structures", "dsa");
        add("Algorithms", "algorithms");
        add("OOP", "oop", "object oriented", "object-oriented");
        add("System Design", "system design");
        add("Agile", "agile", "scrum");
        add("Testing", "testing", "unit testing", "test automation", "selenium");
        add("Android", "android");
        add("Flutter", "flutter");
        add("Cybersecurity", "cybersecurity", "cyber security", "network security");
        add("Networking", "networking", "tcp/ip");
        add("Embedded Systems", "embedded", "arduino", "raspberry pi");
        add("IoT", "iot");
        add("Blockchain", "blockchain", "solidity");
        add("Hadoop", "hadoop");
        add("Spark", "spark", "pyspark");
        add("Kafka", "kafka");
        add("Communication", "communication");
        add("Leadership", "leadership", "team lead");
        add("Problem Solving", "problem solving", "problem-solving");
    }

    private static void add(String canonical, String... aliases) {
        SKILLS.put(canonical, Arrays.asList(aliases));
    }

    private static final String[] ACTION_VERBS = {
            "developed", "built", "designed", "implemented", "created", "led", "managed", "optimized",
            "optimised", "improved", "reduced", "increased", "deployed", "automated", "integrated",
            "analyzed", "analysed", "engineered", "architected", "launched", "delivered", "migrated",
            "refactored", "collaborated", "trained", "tested", "debugged", "published", "won", "organized"
    };

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern PHONE = Pattern.compile("(\\+?\\d[\\d\\s().-]{8,}\\d)");
    private static final Pattern LINKEDIN = Pattern.compile("linkedin\\.com/", Pattern.CASE_INSENSITIVE);
    private static final Pattern GITHUB = Pattern.compile("github\\.com/", Pattern.CASE_INSENSITIVE);
    private static final Pattern NUMBERS = Pattern.compile("\\b\\d+(\\.\\d+)?\\s?(%|x|k|\\+)|\\b\\d{2,}\\b");

    private AtsAnalyzer() {}

    /** All canonical skill names the analyzer knows (used to build target keyword lists). */
    public static Set<String> knownSkills() {
        return SKILLS.keySet();
    }

    /** Skills mentioned in free text (resume or job description), in canonical form. */
    public static Set<String> extractSkills(String text) {
        Set<String> found = new LinkedHashSet<>();
        if (text == null || text.isBlank()) return found;
        String lower = " " + text.toLowerCase(Locale.ROOT).replaceAll("[\\r\\n\\t]+", " ") + " ";
        for (Map.Entry<String, List<String>> e : SKILLS.entrySet()) {
            for (String alias : e.getValue()) {
                if (containsTerm(lower, alias)) {
                    found.add(e.getKey());
                    break;
                }
            }
        }
        return found;
    }

    /** Whole-word match that also works for terms such as "c++", "c#", "node.js". */
    static boolean containsTerm(String paddedLower, String term) {
        int from = 0;
        while (true) {
            int i = paddedLower.indexOf(term, from);
            if (i < 0) return false;
            char before = paddedLower.charAt(i - 1);
            int endIdx = i + term.length();
            char after = endIdx < paddedLower.length() ? paddedLower.charAt(endIdx) : ' ';
            if (!Character.isLetterOrDigit(before) && !isTermCharContinuation(term, after)) return true;
            from = i + 1;
        }
    }

    private static boolean isTermCharContinuation(String term, char after) {
        if (Character.isLetterOrDigit(after)) return true;
        // "c" must not match "c++"/"c#"; "java" must not match "java.util"? (allow) 
        return (term.equals("c") || term.equals("r")) && (after == '+' || after == '#');
    }

    /**
     * Analyze a resume.
     *
     * @param resumeText     text extracted from the PDF
     * @param targetKeywords skills the target job asks for (canonical or raw); may be empty
     * @param targetLabel    human label of the target (job title); may be null
     */
    public static Map<String, Object> analyze(String resumeText, Collection<String> targetKeywords, String targetLabel) {
        String text = resumeText == null ? "" : resumeText;
        String lower = text.toLowerCase(Locale.ROOT);
        int wordCount = text.isBlank() ? 0 : text.trim().split("\\s+").length;

        Map<String, Object> out = new LinkedHashMap<>();
        List<String> suggestions = new ArrayList<>();
        List<Map<String, Object>> breakdown = new ArrayList<>();

        if (wordCount < 40) {
            out.put("readable", false);
            out.put("score", 0);
            out.put("grade", "Not readable");
            out.put("summary", "Almost no text could be extracted from this PDF. It is probably a scanned image or "
                    + "uses outlined fonts, so an ATS would see an empty resume. Export it again from Word, Google Docs "
                    + "or LaTeX as a text-based PDF.");
            out.put("breakdown", breakdown);
            out.put("suggestions", List.of("Export the resume as a text-based PDF (not a photo or scan) and upload it again."));
            out.put("wordCount", wordCount);
            out.put("engine", "offline-rules");
            return out;
        }

        // ---- Sections (20) ----
        Map<String, Pattern> sectionPatterns = new LinkedHashMap<>();
        sectionPatterns.put("Education", Pattern.compile("(?m)^\\s*(education|academic)"));
        sectionPatterns.put("Experience or Internships", Pattern.compile("(?m)^\\s*(work experience|experience|internships?|employment)"));
        sectionPatterns.put("Projects", Pattern.compile("(?m)^\\s*(projects?|personal projects|academic projects)"));
        sectionPatterns.put("Skills", Pattern.compile("(?m)^\\s*(technical skills|skills|core competencies|technologies)"));
        sectionPatterns.put("Achievements or Certifications", Pattern.compile("(?m)^\\s*(achievements?|certifications?|awards|accomplishments|positions? of responsibility)"));
        List<String> presentSections = new ArrayList<>();
        List<String> missingSections = new ArrayList<>();
        for (Map.Entry<String, Pattern> e : sectionPatterns.entrySet()) {
            if (e.getValue().matcher(lower).find()) presentSections.add(e.getKey());
            else missingSections.add(e.getKey());
        }
        int sectionPts = presentSections.size() * 4;
        for (String m : missingSections) {
            suggestions.add("Add a clear \"" + m + "\" heading. ATS parsers look for standard section names.");
        }
        breakdown.add(item("Section completeness", sectionPts, 20,
                presentSections.size() + " of 5 standard sections found."));

        // ---- Contact (10) ----
        boolean hasEmail = EMAIL.matcher(text).find();
        boolean hasPhone = PHONE.matcher(text).find();
        boolean hasLinkedIn = LINKEDIN.matcher(text).find();
        boolean hasGithub = GITHUB.matcher(text).find();
        int contactPts = (hasEmail ? 4 : 0) + (hasPhone ? 3 : 0) + (hasLinkedIn ? 2 : 0) + (hasGithub ? 1 : 0);
        if (!hasEmail) suggestions.add("Put your email address at the top of the resume.");
        if (!hasPhone) suggestions.add("Add a phone number in the header.");
        if (!hasLinkedIn) suggestions.add("Add your LinkedIn profile URL.");
        if (!hasGithub) suggestions.add("Link your GitHub profile so recruiters can see your code.");
        breakdown.add(item("Contact details", contactPts, 10,
                "Email " + yn(hasEmail) + ", phone " + yn(hasPhone) + ", LinkedIn " + yn(hasLinkedIn) + ", GitHub " + yn(hasGithub) + "."));

        // ---- Keywords (40) ----
        Set<String> resumeSkills = extractSkills(text);
        Set<String> targets = new LinkedHashSet<>();
        if (targetKeywords != null) {
            for (String k : targetKeywords) {
                if (k == null || k.isBlank()) continue;
                Set<String> canon = extractSkills(k);
                if (canon.isEmpty()) targets.add(k.trim()); else targets.addAll(canon);
            }
        }
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        int keywordPts;
        String keywordNote;
        if (targets.isEmpty()) {
            // No target job: judge breadth of recognised skills (12 or more gets full marks).
            keywordPts = (int) Math.round(40.0 * Math.min(resumeSkills.size(), 12) / 12.0);
            matched.addAll(resumeSkills);
            keywordNote = resumeSkills.size() + " recognised skills found. Pick a target job to measure fit against it.";
            if (resumeSkills.size() < 8) suggestions.add("List more relevant technical skills. Only " + resumeSkills.size() + " recognised skills were found.");
        } else {
            String resumeLower = " " + lower.replaceAll("[\\r\\n\\t]+", " ") + " ";
            for (String t : targets) {
                boolean hit = resumeSkills.contains(t) || containsTerm(resumeLower, t.toLowerCase(Locale.ROOT));
                if (hit) matched.add(t); else missing.add(t);
            }
            keywordPts = (int) Math.round(40.0 * matched.size() / targets.size());
            keywordNote = matched.size() + " of " + targets.size() + " required skills found"
                    + (targetLabel != null ? " for \"" + targetLabel + "\"" : "") + ".";
            if (!missing.isEmpty()) {
                suggestions.add("Missing keywords for this job: " + String.join(", ", missing.subList(0, Math.min(8, missing.size())))
                        + ". Add them where you genuinely have the experience, in your skills list and project bullets.");
            }
        }
        breakdown.add(item("Keyword match", keywordPts, 40, keywordNote));

        // ---- Impact language (15) ----
        int verbs = 0;
        for (String v : ACTION_VERBS) {
            Matcher m = Pattern.compile("\\b" + v + "\\b").matcher(lower);
            while (m.find()) verbs++;
        }
        int numbers = 0;
        Matcher nm = NUMBERS.matcher(text);
        while (nm.find()) numbers++;
        int verbPts = Math.min(verbs, 8);             // up to 8 points
        int numPts = Math.min(numbers, 7);            // up to 7 points
        if (verbs < 5) suggestions.add("Start bullet points with strong action verbs such as Built, Designed, Optimized, Led.");
        if (numbers < 4) suggestions.add("Quantify your impact: add numbers such as users, % improvement, response time, team size.");
        breakdown.add(item("Impact language", verbPts + numPts, 15,
                verbs + " action verbs and " + numbers + " numbers or metrics found."));

        // ---- Length & readability (15) ----
        int lenPts;
        String lenNote;
        if (wordCount >= 250 && wordCount <= 900) {
            lenPts = 15;
            lenNote = wordCount + " words: a good length for a one or two page resume.";
        } else if (wordCount < 250) {
            lenPts = Math.max(3, 15 * wordCount / 250);
            lenNote = wordCount + " words: too short.";
            suggestions.add("The resume is thin (" + wordCount + " words). Describe projects and internships with 2 or 3 bullets each.");
        } else {
            lenPts = Math.max(6, 15 - (wordCount - 900) / 60);
            lenNote = wordCount + " words: too long for a fresher resume.";
            suggestions.add("Trim the resume to one or two pages (" + wordCount + " words now).");
        }
        breakdown.add(item("Length and readability", lenPts, 15, lenNote));

        int total = 0;
        for (Map<String, Object> b : breakdown) total += (Integer) b.get("points");
        total = Math.max(0, Math.min(100, total));

        out.put("readable", true);
        out.put("score", total);
        out.put("grade", total >= 80 ? "Strong" : total >= 60 ? "Good, needs polish" : total >= 40 ? "Needs work" : "Weak");
        out.put("target", targetLabel);
        out.put("matchedKeywords", matched);
        out.put("missingKeywords", missing);
        out.put("detectedSkills", new ArrayList<>(resumeSkills));
        out.put("sectionsFound", presentSections);
        out.put("sectionsMissing", missingSections);
        out.put("wordCount", wordCount);
        out.put("breakdown", breakdown);
        out.put("suggestions", suggestions);
        out.put("summary", "ATS score " + total + "/100 (" + out.get("grade") + "). "
                + (targets.isEmpty() ? "No target job selected, so keyword fit was judged on skill breadth."
                : matched.size() + " of " + targets.size() + " target keywords matched."));
        out.put("engine", "offline-rules");
        return out;
    }

    private static Map<String, Object> item(String name, int points, int max, String note) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("category", name);
        m.put("points", Math.min(points, max));
        m.put("max", max);
        m.put("detail", note);
        return m;
    }

    private static String yn(boolean b) {
        return b ? "found" : "missing";
    }
}
