import React, { useEffect } from 'react';
import { AppRouter } from './routes/AppRouter';
import { useGameStore } from './store/useGameStore';

export const App: React.FC = () => {
  const hydrateSession = useGameStore((s) => s.hydrateSession);

  useEffect(() => {
    void hydrateSession();
  }, [hydrateSession]);

  return <AppRouter />;
};

export default App;
