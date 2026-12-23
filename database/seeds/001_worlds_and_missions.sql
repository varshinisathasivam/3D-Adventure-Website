-- ============================================================================
-- VERDANTIA — Seed 001: Reference Worlds, Badges, and Rewards (Idempotent)
-- Safe to run multiple times using INSERT IGNORE.
-- ============================================================================

USE verdantia_db;

INSERT IGNORE INTO worlds (id, name, subtitle, description, theme_color, accent_color, unlock_level, environment_focus) VALUES
  ('forest', 'Green Forest', 'Emerald Canopy Sanctuary', 'A lush woodland recovering from deforestation and litter. Plant native saplings, protect endangered wildlife, and restore the ancient river valley.', '#10b981', '#34d399', 1, 'Reforestation, Wildlife Protection & Waste Sorting'),
  ('ocean', 'Blue Ocean', 'Turquoise Coral Abyss', 'Dive beneath crystal waves to clear drifting microplastics, revive bleached coral reefs, and safeguard gentle marine life.', '#14b8a6', '#38bdf8', 1, 'Marine Cleanup, Coral Revival & Sustainable Fishing'),
  ('desert', 'Desert World', 'Sunlit Oasis Dunes', 'Transform arid golden dunes through smart water harvesting, solar shade, and native drought-resistant flora.', '#f59e0b', '#facc15', 2, 'Water Conservation, Oasis Revival & Soil Retention'),
  ('future-city', 'Future City', 'Solaris Eco-Metropolis', 'Upgrade a smog-heavy skyline into a clean, circular eco-city powered by wind, solar canopies, and vertical gardens.', '#8b5cf6', '#38bdf8', 3, 'Renewable Energy, Clean Transit & Zero-Waste Design');

INSERT IGNORE INTO badges (id, title, description, icon, category, requirement_text, color) VALUES
  ('first-step', 'First Sprout', 'Complete your very first environmental mission on Verdantia.', 'Sprout', 'milestone', 'Complete 1 mission', '#10b981'),
  ('avatar-crafter', 'Identity Forged', 'Customize and save your personal Verdantia explorer avatar.', 'UserCheck', 'milestone', 'Save custom avatar', '#38bdf8'),
  ('forest-guardian', 'Forest Guardian', 'Complete all 5 missions in the Green Forest world.', 'Trees', 'world', '5/5 Green Forest missions', '#22c55e'),
  ('ocean-protector', 'Ocean Protector', 'Complete all 5 missions in the Blue Ocean world.', 'Waves', 'world', '5/5 Blue Ocean missions', '#14b8a6'),
  ('desert-weaver', 'Oasis Weaver', 'Complete all 5 missions in the Desert World.', 'Sun', 'world', '5/5 Desert World missions', '#f59e0b'),
  ('city-architect', 'Solaris Architect', 'Complete all 5 missions in the Future City world.', 'Zap', 'world', '5/5 Future City missions', '#8b5cf6'),
  ('xp-500', 'Planetary Catalyst', 'Accumulate 500 or more Experience Points across Verdantia.', 'Sparkles', 'milestone', 'Reach 500 XP', '#facc15'),
  ('planet-restorer', 'Living Planet Savior', 'Complete all 20 missions across all four worlds of Verdantia.', 'Globe', 'mastery', '20/20 missions completed', '#34d399');

INSERT IGNORE INTO rewards (id, title, description, xp_bonus, requirement_type, requirement_value) VALUES
  ('rew-starter', 'Seedling Kit', 'Earned on completing your first mission.', 25, 'missions', 1),
  ('rew-forest', 'Canopy Emblem', 'Complete all 5 Green Forest missions.', 50, 'world_forest', 5),
  ('rew-ocean', 'Coral Crest', 'Complete all 5 Blue Ocean missions.', 50, 'world_ocean', 5),
  ('rew-desert', 'Oasis Vessel', 'Complete all 5 Desert World missions.', 50, 'world_desert', 5),
  ('rew-city', 'Solaris Beacon', 'Complete all 5 Future City missions.', 50, 'world_future-city', 5);
