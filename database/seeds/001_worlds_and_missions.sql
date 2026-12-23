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
