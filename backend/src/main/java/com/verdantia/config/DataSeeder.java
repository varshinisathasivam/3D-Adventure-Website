package com.verdantia.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final WorldRepository worldRepository;
    private final MissionRepository missionRepository;
    private final MissionQuestionRepository questionRepository;
    private final BadgeRepository badgeRepository;
    private final RewardRepository rewardRepository;
    private final ObjectMapper objectMapper;

    public DataSeeder(WorldRepository worldRepository,
                      MissionRepository missionRepository,
                      MissionQuestionRepository questionRepository,
                      BadgeRepository badgeRepository,
                      RewardRepository rewardRepository,
                      ObjectMapper objectMapper) {
        this.worldRepository = worldRepository;
        this.missionRepository = missionRepository;
        this.questionRepository = questionRepository;
        this.badgeRepository = badgeRepository;
        this.rewardRepository = rewardRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (worldRepository.count() == 0) {
            seedWorlds();
        }
        if (missionRepository.count() == 0) {
            seedMissions();
        }
        if (badgeRepository.count() == 0) {
            seedBadges();
        }
        if (rewardRepository.count() == 0) {
            seedRewards();
        }
    }

    private void seedWorlds() {
        worldRepository.saveAll(List.of(
                new World("forest", "Green Forest", "Emerald Canopy Sanctuary",
                        "A lush woodland recovering from deforestation and litter. Plant native saplings, protect endangered wildlife, and restore the ancient river valley.",
                        "#10b981", "#34d399", 1, "Reforestation, Wildlife Protection & Waste Sorting"),
                new World("ocean", "Blue Ocean", "Turquoise Coral Abyss",
                        "Dive beneath crystal waves to clear drifting microplastics, revive bleached coral reefs, and safeguard gentle marine life.",
                        "#14b8a6", "#38bdf8", 1, "Marine Cleanup, Coral Revival & Sustainable Fishing"),
                new World("desert", "Desert World", "Sunlit Oasis Dunes",
                        "Transform arid golden dunes through smart water harvesting, solar shade, and native drought-resistant flora.",
                        "#f59e0b", "#facc15", 2, "Water Conservation, Oasis Revival & Soil Retention"),
                new World("future-city", "Future City", "Solaris Eco-Metropolis",
                        "Upgrade a smog-heavy skyline into a clean, circular eco-city powered by wind, solar canopies, and vertical gardens.",
                        "#8b5cf6", "#38bdf8", 3, "Renewable Energy, Clean Transit & Zero-Waste Design")
        ));
    }

    private void seedMissions() throws Exception {
        World forest = worldRepository.findById("forest").orElseThrow();
        World ocean = worldRepository.findById("ocean").orElseThrow();
        World desert = worldRepository.findById("desert").orElseThrow();
        World city = worldRepository.findById("future-city").orElseThrow();

        // Forest
        addMission("forest-1", forest, 1, "Tree Planting Challenge", "Replant barren slopes with native oak, pine, and birch saplings.", "Choose the best reforestation strategy to rebuild a resilient forest canopy along the upper ridge.", "Easy", 80, "Whispering Clearing", -4.5, 0.2, -3.0,
                List.of(
                        q("f1-q1", 1, "Why should we plant a mix of native tree species instead of a single fast-growing species?", List.of("Mixed native trees resist pests, support local wildlife, and stabilize soil better", "Single-species plantations always grow 10x faster and need zero water", "Mixed trees prevent rain from reaching the forest floor"), 0, "Biodiverse native forests create layered habitats, resist disease outbreaks, and build richer soil."),
                        q("f1-q2", 2, "What is the best time to water newly planted saplings in a temperate forest?", List.of("High noon under direct sunlight", "Early morning or late afternoon to minimize evaporation", "Only once a year during winter frost"), 1, "Watering in cooler hours lets moisture soak into the root zone before the sun evaporates it.")
                ));
        addMission("forest-2", forest, 2, "Wildlife Protection", "Establish safe wildlife corridors and protect nesting habitats.", "Answer how to reconnect fragmented habitats so forest deer, foxes, and birds can thrive.", "Easy", 85, "Mossy Hollow", 4.2, 0.2, -2.5,
                List.of(
                        q("f2-q1", 1, "How does a wildlife corridor help forest animals?", List.of("It links isolated habitats so animals can find food, water, and mates safely", "It keeps all animals locked inside a small fenced pen", "It replaces natural trees with paved highways"), 0, "Corridors prevent habitat isolation and reduce dangerous road crossings for migrating wildlife."),
                        q("f2-q2", 2, "Which action best protects ground-nesting forest birds during spring?", List.of("Clearing all undergrowth with heavy machinery", "Keeping dogs leashed and staying on marked trails", "Playing loud speakers near nesting groves"), 1, "Staying on marked trails avoids trampling nests and prevents stress to parent birds.")
                ));
        addMission("forest-3", forest, 3, "Forest Waste Sorting", "Clear dumped litter and sort plastics, metals, and organics properly.", "Identify the correct sorting and disposal method for waste found along the forest trail.", "Medium", 95, "Riverbank Trail", -2.0, 0.2, 3.8,
                List.of(
                        q("f3-q1", 1, "You find aluminum cans, glass bottles, and food scraps at a campsite. How should they be sorted?", List.of("Bury everything in the soil so it disappears", "Rinse and recycle cans/glass; compost or pack out food scraps", "Burn the cans and plastic in a campfire"), 1, "Aluminum and glass are infinitely recyclable, while burning waste releases toxic fumes and burying trash harms wildlife."),
                        q("f3-q2", 2, "Why is leaving even biodegradable fruit peels on a forest trail discouraged?", List.of("They attract wildlife to roads and alter natural animal diets", "They turn into solid plastic after 2 days", "They immediately kill mature oak trees"), 0, "Food scraps can habituate animals to human trails and take months to decompose in dry or cool climates.")
                ));
        addMission("forest-4", forest, 4, "Deforestation Awareness", "Protect old-growth trees and promote certified sustainable timber.", "Evaluate how communities can meet resource needs without destroying ancient forests.", "Medium", 100, "Elder Grove", 3.6, 0.2, 3.4,
                List.of(
                        q("f4-q1", 1, "Why are old-growth trees especially valuable compared to young saplings?", List.of("They store massive amounts of carbon and host complex fungal and animal networks", "They consume more oxygen than they produce", "They have no roots and float on water"), 0, "Old-growth trees are irreplaceable carbon reservoirs and biodiversity anchors built over centuries."),
                        q("f4-q2", 2, "Which consumer choice helps reduce illegal deforestation?", List.of("Choosing products with verified sustainable forestry certifications and recycled paper", "Using single-use paper towels for every spill", "Buying unlabelled tropical hardwood"), 0, "Certified sustainable and recycled paper products reduce demand for destructive clear-cutting.")
                ));
        addMission("forest-5", forest, 5, "Restore the Forest", "Complete the watershed revival and awaken the emerald canopy.", "Combine soil restoration, riparian buffers, and community stewardship to fully heal the forest.", "Hard", 120, "Heartwood Shrine", 0, 0.3, -4.8,
                List.of(
                        q("f5-q1", 1, "What is a riparian buffer along a forest river?", List.of("A concrete wall blocking all animals from the river", "A vegetated strip of trees and shrubs that filters runoff and prevents erosion", "A chemical tank that bleaches river stones"), 1, "Riparian buffers trap sediment, absorb excess nutrients, and shade streams to keep water cool for fish."),
                        q("f5-q2", 2, "What keeps a restored forest healthy over decades?", List.of("Ongoing community monitoring, invasive species control, and fire-wise management", "Abandoning the site while dumping industrial runoff nearby", "Removing all deadwood and fallen leaves permanently"), 0, "Long-term stewardship ensures young trees survive, invasive weeds are managed, and natural nutrient cycles continue.")
                ));

        // Ocean
        addMission("ocean-1", ocean, 1, "Surface Plastic Sweep", "Remove drifting plastic bottles and ghost nets from the upper currents.", "Select the safest, most effective ocean cleanup practices to protect surface swimmers.", "Easy", 80, "Sunlit Lagoon", -4.0, 1.2, -2.5,
                List.of(
                        q("o1-q1", 1, "Why are abandoned \"ghost\" fishing nets so dangerous to marine life?", List.of("They continue trapping fish, turtles, and dolphins for years", "They dissolve harmlessly in 10 minutes", "They turn into coral reefs overnight"), 0, "Ghost gear entangles marine animals and damages reefs long after being lost at sea."),
                        q("o1-q2", 2, "What is the most impactful way to stop ocean plastic long-term?", List.of("Reduce single-use plastics and improve land-based waste capture before it reaches rivers", "Pour soap into the ocean to sink plastics", "Dump plastic only in deep trenches"), 0, "Stopping plastic at the source and intercepting river waste prevents it from breaking into microplastics.")
                ));
        addMission("ocean-2", ocean, 2, "Coral Reef Revival", "Reduce reef stressors and help bleached coral colonies recover.", "Learn what causes coral bleaching and how to support reef resilience.", "Easy", 90, "Prism Reef", 3.8, -0.5, -2.0,
                List.of(
                        q("o2-q1", 1, "What happens when coral reefs bleach?", List.of("Stressed corals expel the colorful symbiotic algae that feed them", "Corals paint themselves white to attract sharks", "Corals turn into solid quartz rocks"), 0, "Warm water or pollution causes corals to expel zooxanthellae algae, starving them unless conditions stabilize."),
                        q("o2-q2", 2, "Which sunscreen habit helps protect coastal coral reefs?", List.of("Using reef-safe mineral sunscreens without oxybenzone or octinoxate", "Applying extra chemical spray right before diving", "Scrubbing corals with sponges"), 0, "Certain UV-filtering chemicals harm coral larvae and increase bleaching risk.")
                ));
        addMission("ocean-3", ocean, 3, "Microplastic Filter", "Prevent synthetic microfibers from entering the marine food web.", "Identify where microplastics come from and how to trap them before they reach the sea.", "Medium", 95, "Kelp Trench", -2.8, -0.8, 3.5,
                List.of(q("o3-q1", 1, "Which everyday household activity releases thousands of synthetic microfibers into waterways?", List.of("Washing synthetic fleece and polyester clothes without a microfiber filter", "Boiling tap water in a steel kettle", "Sweeping a wooden floor"), 0, "Synthetic textiles shed tiny plastic fibers in the wash; laundry filters and natural fibers help cut this pollution.")));
        addMission("ocean-4", ocean, 4, "Seagrass Meadow Care", "Protect underwater seagrass beds that store blue carbon and shelter fry.", "Discover why seagrass meadows are vital nurseries for the Blue Ocean.", "Medium", 100, "Emerald Shoals", 3.0, -0.6, 3.2,
                List.of(q("o4-q1", 1, "Why are seagrass meadows called \"blue carbon\" powerhouses?", List.of("They capture and store carbon in seabed sediments far faster per hectare than many land forests", "They glow bright blue only at midnight", "They produce crude oil"), 0, "Seagrasses trap organic carbon deep in oxygen-poor seabed mud where it stays locked away for centuries.")));
        addMission("ocean-5", ocean, 5, "Sanctuary of the Deep", "Establish a marine protected zone so fish populations rebound.", "Balance sustainable livelihoods with marine sanctuaries to restore the ocean.", "Hard", 120, "Abyssal Arch", 0, -0.4, -4.5,
                List.of(q("o5-q1", 1, "How do well-managed Marine Protected Areas (MPAs) benefit nearby fisheries?", List.of("Fish grow larger and reproduce inside the sanctuary, spilling over into surrounding waters", "They drain all water out of the bay", "They ban all marine scientists from studying the sea"), 0, "Healthy breeding populations inside MPAs replenish adjacent fishing grounds through the spillover effect.")));

        // Desert
        addMission("desert-1", desert, 1, "Dew & Rainwater Harvest", "Capture scarce morning dew and seasonal rain for the oasis.", "Choose smart water-harvesting techniques suited for arid landscapes.", "Easy", 85, "Mirage Ridge", -4.2, 0.3, -2.5,
                List.of(q("d1-q1", 1, "How do fog and dew nets help arid communities?", List.of("Fine mesh captures airborne moisture droplets and funnels clean water into storage tanks", "They heat the sand to create steam", "They block all sunlight from reaching solar panels"), 0, "Passive fog/dew harvesters collect fresh water without electricity in dry coastal or highland deserts.")));
        addMission("desert-2", desert, 2, "Drip Irrigation Design", "Replace wasteful flood channels with precision root-zone watering.", "Optimize oasis agriculture while conserving precious groundwater.", "Easy", 90, "Golden Basin", 4.0, 0.2, -2.2,
                List.of(q("d2-q1", 1, "Why is drip irrigation ideal for desert farming?", List.of("It delivers water slowly right to plant roots, slashing evaporation loss", "It sprays water high into hot desert winds", "It requires flooding the entire dune"), 0, "Drip irrigation can save 40-60% more water than surface flooding while keeping soil healthy.")));
        addMission("desert-3", desert, 3, "Dune Stabilization", "Plant native hardy shrubs to halt desertification and sandstorms.", "Select biological methods to anchor shifting sands.", "Medium", 100, "Windward Dunes", -3.0, 0.3, 3.6,
                List.of(q("d3-q1", 1, "How do native desert shrubs prevent desertification?", List.of("Their deep roots bind loose sand and their stems slow ground-level wind erosion", "They melt sand into glass", "They absorb all groundwater and leave none for anything else"), 0, "Drought-adapted shrubs anchor soil, trap organic matter, and create micro-shade for other seedlings.")));
        addMission("desert-4", desert, 4, "Solar Shade Oasis", "Use agrivoltaics to generate clean power while shading crops.", "Combine solar energy with desert cultivation for mutual benefit.", "Medium", 105, "Sunstone Terrace", 3.2, 0.3, 3.4,
                List.of(q("d4-q1", 1, "What is agrivoltaics in a sunny desert?", List.of("Growing shade-tolerant crops beneath elevated solar panels, cooling the panels and reducing plant water stress", "Covering every oasis pond with black asphalt", "Replacing all desert plants with plastic models"), 0, "Elevated solar arrays reduce heat stress and evaporation on crops, while plant transpiration cools panels to boost efficiency.")));
        addMission("desert-5", desert, 5, "Revive the Great Oasis", "Balance aquifer recharge and native palm groves for lasting life.", "Complete the final desert restoration plan.", "Hard", 125, "Emerald Spring", 0, 0.2, 0.5,
                List.of(q("d5-q1", 1, "What happens if an oasis aquifer is pumped faster than rainfall and recharge can refill it?", List.of("The water table drops, springs dry up, and soil salinity can rise", "The aquifer magically doubles in size", "Sand turns into ocean water"), 0, "Sustainable withdrawal rates and recharge basins keep oasis springs flowing for future generations.")));

        // Future City
        addMission("city-1", city, 1, "Solar Canopy Grid", "Install rooftop solar and smart battery storage across city towers.", "Choose the clean energy upgrade that powers the city day and night.", "Easy", 90, "Helios Plaza", -4.2, 0.2, -3.0,
                List.of(q("c1-q1", 1, "Why are grid-scale batteries paired with rooftop solar panels?", List.of("They store surplus daytime solar power for evening and cloudy-day demand", "They make solar panels spin like windmills", "They burn coal when the sun is shining"), 0, "Energy storage smooths out renewable supply and reduces reliance on fossil-fuel peaker plants.")));
        addMission("city-2", city, 2, "Zero-Emission Transit", "Replace congested fuel lanes with electric trams and bike greenways.", "Design a cleaner, quieter urban mobility network.", "Easy", 95, "Skyline Boulevard", 4.2, 0.2, -2.5,
                List.of(q("c2-q1", 1, "Which urban transport mix cuts city emissions and traffic congestion most effectively?", List.of("Walkable neighborhoods, protected bike lanes, and electrified public transit", "Removing all sidewalks to add extra highway lanes", "Requiring every commuter to drive a separate diesel truck"), 0, "Prioritizing transit, walking, and cycling moves far more people per meter of street with minimal emissions.")));
        addMission("city-3", city, 3, "Vertical Garden Towers", "Cool urban heat islands with living green facades and pocket parks.", "Discover how urban greenery transforms concrete skylines.", "Medium", 105, "Verdant Spire", -3.2, 0.2, 3.4,
                List.of(q("c3-q1", 1, "How do vertical gardens and urban trees reduce the \"urban heat island\" effect?", List.of("They provide shade and cool the air through evapotranspiration while absorbing stormwater", "They trap exhaust fumes inside bedrooms", "They raise street temperatures by 10C"), 0, "Urban greenery cools city surfaces, lowers building AC demand, and filters particulate pollution.")));
        addMission("city-4", city, 4, "Circular E-Waste Hub", "Recover rare metals and repair electronics instead of landfilling them.", "Apply circular economy principles to city electronics and materials.", "Medium", 110, "Circular Foundry", 3.4, 0.2, 3.2,
                List.of(q("c4-q1", 1, "What is the best first step in a circular economy for city electronics?", List.of("Design for repair and reuse, then safely recycle precious metals at end-of-life", "Throw old phones into household trash bins", "Incinerate circuit boards in open pits"), 0, "Repairing and refurbishing extends device life, and formal recycling recovers gold, copper, and lithium safely.")));
        addMission("city-5", city, 5, "Carbon-Neutral Solaris", "Synchronize wind turbines, smart grids, and green architecture.", "Complete the transformation into a living, net-zero Future City.", "Hard", 130, "Aether Core", 0, 0.3, -4.4,
                List.of(q("c5-q1", 1, "What makes a city truly \"net-zero\" and climate-resilient?", List.of("Clean renewable energy, energy-efficient buildings, circular waste systems, and abundant urban nature", "Painting coal plants green", "Turning off all streetlamps permanently"), 0, "True sustainability integrates clean power, efficient design, circular materials, and thriving urban ecosystems.")));
    }

    private record QSeed(String id, int order, String prompt, List<String> options, int correctIndex, String explanation) {}

    private QSeed q(String id, int order, String prompt, List<String> options, int correctIndex, String explanation) {
        return new QSeed(id, order, prompt, options, correctIndex, explanation);
    }

    private void addMission(String id, World world, int order, String title, String shortDesc,
                            String instructions, String difficulty, int xp, String loc,
                            double x, double y, double z, List<QSeed> qs) throws Exception {
        Mission m = missionRepository.save(new Mission(id, world, order, title, shortDesc, instructions, difficulty, xp, 20, loc, x, y, z));
        for (QSeed qsItem : qs) {
            questionRepository.save(new MissionQuestion(
                    qsItem.id(), m, qsItem.order(), qsItem.prompt(),
                    objectMapper.writeValueAsString(qsItem.options()), qsItem.correctIndex(), qsItem.explanation()
            ));
        }
    }

    private void seedBadges() {
        badgeRepository.saveAll(List.of(
                new Badge("first-step", "First Sprout", "Complete your very first environmental mission on Verdantia.", "Sprout", "milestone", "Complete 1 mission", "#10b981"),
                new Badge("avatar-crafter", "Identity Forged", "Customize and save your personal Verdantia explorer avatar.", "UserCheck", "milestone", "Save custom avatar", "#38bdf8"),
                new Badge("forest-guardian", "Forest Guardian", "Complete all 5 missions in the Green Forest world.", "Trees", "world", "5/5 Green Forest missions", "#22c55e"),
                new Badge("ocean-protector", "Ocean Protector", "Complete all 5 missions in the Blue Ocean world.", "Waves", "world", "5/5 Blue Ocean missions", "#14b8a6"),
                new Badge("desert-weaver", "Oasis Weaver", "Complete all 5 missions in the Desert World.", "Sun", "world", "5/5 Desert World missions", "#f59e0b"),
                new Badge("city-architect", "Solaris Architect", "Complete all 5 missions in the Future City world.", "Zap", "world", "5/5 Future City missions", "#8b5cf6"),
                new Badge("xp-500", "Planetary Catalyst", "Accumulate 500 or more Experience Points across Verdantia.", "Sparkles", "milestone", "Reach 500 XP", "#facc15"),
                new Badge("planet-restorer", "Living Planet Savior", "Complete all 20 missions across all four worlds of Verdantia.", "Globe", "mastery", "20/20 missions completed", "#34d399")
        ));
    }

    private void seedRewards() {
        rewardRepository.saveAll(List.of(
                new Reward("rew-starter", "Seedling Kit", "Earned on completing your first mission.", 25, "missions", 1),
                new Reward("rew-forest", "Canopy Emblem", "Complete all 5 Green Forest missions.", 50, "world_forest", 5),
                new Reward("rew-ocean", "Coral Crest", "Complete all 5 Blue Ocean missions.", 50, "world_ocean", 5),
                new Reward("rew-desert", "Oasis Vessel", "Complete all 5 Desert World missions.", 50, "world_desert", 5),
                new Reward("rew-city", "Solaris Beacon", "Complete all 5 Future City missions.", 50, "world_future-city", 5)
        ));
    }
}
