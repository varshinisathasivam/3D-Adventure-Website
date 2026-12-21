import { describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { LandingPage } from '../pages/Landing/LandingPage';
import { AuthPage } from '../pages/Auth/AuthPage';
import { CompanionPage } from '../pages/Companion/CompanionPage';
import { MissionCenterPage } from '../pages/MissionCenter/MissionCenterPage';
import { DashboardPage } from '../pages/Dashboard/DashboardPage';
import { RewardsPage } from '../pages/Rewards/RewardsPage';
import { LeaderboardPage } from '../pages/Leaderboard/LeaderboardPage';
import { ProfilePage } from '../pages/Profile/ProfilePage';
import { WorldPlayPage } from '../pages/Worlds/WorldPlayPage';
import { MissionModal } from '../components/missions/MissionModal';
import { MISSIONS_DATA } from '../data/missions/missionsData';

const ROUTER_FUTURE = { v7_startTransition: true, v7_relativeSplatPath: true };

describe('Verdantia UI Pages', () => {
  it('renders LandingPage with tagline and WebGL 2D fallback in headless jsdom', () => {
    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <LandingPage />
      </MemoryRouter>,
    );
    expect(screen.getAllByText(/Play\. Explore\. Protect\. Transform\./i).length).toBeGreaterThanOrEqual(1);
    expect(screen.getByText(/Start Adventure/i)).toBeInTheDocument();
    expect(screen.getByText(/Verdantia Living Planet/i)).toBeInTheDocument();
  });

  it('validates AuthPage email and password fields', () => {
    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <AuthPage />
      </MemoryRouter>,
    );
    fireEvent.click(screen.getByRole('button', { name: /Sign In \(Demo\)/i }));
    expect(screen.getByRole('alert')).toHaveTextContent(/valid email/i);

    fireEvent.change(screen.getByLabelText(/Email Address/i), {
      target: { value: 'test@verdantia.local' },
    });
    fireEvent.change(screen.getByLabelText(/^Password$/i), {
      target: { value: '123' },
    });
    fireEvent.click(screen.getByRole('button', { name: /Sign In \(Demo\)/i }));
    expect(screen.getByRole('alert')).toHaveTextContent(/at least 6 characters/i);
  });

  it('answers questions and manages Clear Chat state in CompanionPage', () => {
    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <CompanionPage />
      </MemoryRouter>,
    );
    const clearBtn = screen.getByRole('button', { name: /Clear chat history/i });
    expect(clearBtn).toBeDisabled();

    const input = screen.getByLabelText(/Ask the Local Eco-Guide/i);
    fireEvent.change(input, { target: { value: 'Tell me about solar renewable energy' } });
    fireEvent.submit(input.closest('form')!);
    expect(screen.getByText(/Grid-scale batteries/i)).toBeInTheDocument();
    expect(clearBtn).not.toBeDisabled();

    fireEvent.click(clearBtn);
    expect(screen.queryByText(/Grid-scale batteries/i)).not.toBeInTheDocument();
    expect(clearBtn).toBeDisabled();
  });

  it('filters missions in MissionCenterPage and renders DashboardPage', () => {
    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <MissionCenterPage />
      </MemoryRouter>,
    );
    expect(screen.getByText(/Tree Planting Challenge/i)).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText(/Filter by world/i), {
      target: { value: 'ocean' },
    });
    expect(screen.queryByText(/Tree Planting Challenge/i)).not.toBeInTheDocument();
    expect(screen.getByText(/Surface Plastic Sweep/i)).toBeInTheDocument();

    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <DashboardPage />
      </MemoryRouter>,
    );
    expect(screen.getByText(/World Restoration Progress/i)).toBeInTheDocument();
  });

  it('filters badges in RewardsPage and toggles period in LeaderboardPage', () => {
    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <RewardsPage />
      </MemoryRouter>,
    );
    fireEvent.click(screen.getByRole('button', { name: /world Badges/i }));
    expect(screen.getByText(/Forest Guardian/i)).toBeInTheDocument();
    expect(screen.queryByText(/First Sprout/i)).not.toBeInTheDocument();

    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <LeaderboardPage />
      </MemoryRouter>,
    );
    fireEvent.click(screen.getByRole('button', { name: /Weekly/i }));
    expect(screen.getByRole('button', { name: /Weekly/i })).toHaveAttribute('aria-pressed', 'true');
  });

  it('validates username and toggles graphics settings in ProfilePage', () => {
    render(
      <MemoryRouter future={ROUTER_FUTURE}>
        <ProfilePage />
      </MemoryRouter>,
    );
    const input = screen.getByLabelText(/Explorer Username/i);
    fireEvent.change(input, { target: { value: 'A' } });
    fireEvent.click(screen.getByRole('button', { name: /Save Username/i }));
    expect(screen.getByRole('alert')).toHaveTextContent(/at least 2 characters/i);

    fireEvent.change(input, { target: { value: 'TerraScout' } });
    fireEvent.click(screen.getByRole('button', { name: /Save Username/i }));
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();

    const lowBtn = screen.getByRole('button', { name: /^low$/i });
    fireEvent.click(lowBtn);
    expect(lowBtn).toHaveAttribute('aria-pressed', 'true');
  });

  it('shows Biome Not Found for invalid world route', () => {
    render(
      <MemoryRouter future={ROUTER_FUTURE} initialEntries={['/world/mars']}>
        <Routes>
          <Route path="/world/:worldId" element={<WorldPlayPage />} />
        </Routes>
      </MemoryRouter>,
    );
    expect(screen.getByText(/Biome Not Found/i)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Back to World Explorer/i })).toHaveAttribute(
      'href',
      '/explore',
    );
  });

  it('resets MissionModal state on mission switch, updates aria-pressed, and closes on backdrop click', () => {
    const onClose = vi.fn();
    const { rerender } = render(
      <MissionModal mission={MISSIONS_DATA[0]} onClose={onClose} />,
    );
    expect(screen.getByText(/Progress: 0\/2 answered/i)).toBeInTheDocument();
    const firstOption = screen.getAllByRole('button')[1];
    fireEvent.click(firstOption);
    expect(firstOption).toHaveAttribute('aria-pressed', 'true');
    expect(screen.getByText(/Progress: 1\/2 answered/i)).toBeInTheDocument();

    rerender(<MissionModal mission={MISSIONS_DATA[1]} onClose={onClose} />);
    expect(screen.getByText(/Progress: 0\/2 answered/i)).toBeInTheDocument();

    fireEvent.click(screen.getByRole('dialog'));
    expect(onClose).toHaveBeenCalledTimes(1);
  });

  it('verifies all mission definitions have unique IDs and valid answer indices', () => {
    const ids = new Set<string>();
    for (const mission of MISSIONS_DATA) {
      expect(ids.has(mission.id)).toBe(false);
      ids.add(mission.id);
      expect(mission.questions.length).toBeGreaterThan(0);
      for (const q of mission.questions) {
        expect(q.options.length).toBeGreaterThanOrEqual(2);
        expect(q.correctIndex).toBeGreaterThanOrEqual(0);
        expect(q.correctIndex).toBeLessThan(q.options.length);
      }
    }
    expect(ids.size).toBe(20);
  });
});
