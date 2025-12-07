import Home from '@/pages/Home.tsx';
import SecurityContextProvider from '@/context/security/security-context-provider';
import { BrowserRouter, Routes, Route } from 'react-router';
import Games from './pages/Games';
import Layout from './components/layout/layout';
import { QueryClientProvider } from '@tanstack/react-query';
import { queryClient } from './lib/query-client';
import { Toaster } from './components/ui/sonner';
import GameDetail from './pages/GameDetail';
import Profile from '@/pages/Profile.tsx';
import LayoutContextProvider from '@/context/layout/layout-context-provider.tsx';
import Play from './pages/Play';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import Lobby from '@/pages/Lobby.tsx';
import Settings from '@/pages/Settings.tsx';

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <SecurityContextProvider>
        <LayoutContextProvider>
          <BrowserRouter>
            <Routes>
              <Route element={<Layout />}>
                <Route path="/" element={<Home />} />
                <Route path="/games" element={<Games />} />
                <Route path="/games/:id" element={<GameDetail />} />
                <Route path="/games/:id/lobby" element={<Lobby />} />
                <Route path="/profile/:id" element={<Profile />} />
                <Route path="/profile/settings" element={<Settings />} />
                <Route path="/games/:id/play" element={<Play />} />
              </Route>
            </Routes>
          </BrowserRouter>
          <Toaster />
        </LayoutContextProvider>
      </SecurityContextProvider>
      <ReactQueryDevtools initialIsOpen={false} />
    </QueryClientProvider>
  );
}

export default App;
