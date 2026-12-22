import React, { useEffect } from 'react';
import { AppRouter } from './routes/AppRouter';
import { useGameStore } from './store/useGameStore';
import { getStoredToken } from './services/api';

export const App: React.FC = () => {
  const hydrateFromBackend = useGameStore((s) => s.hydrateFromBackend);

  useEffect(() => {
    if (getStoredToken()) {
      void hydrateFromBackend();
    }
  }, [hydrateFromBackend]);

  return <AppRouter />;
};

export default App;
