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
import { WebSocketContextProvider } from '@/context/websockets';
import Settings from '@/pages/Settings.tsx';
import { RouteGuard } from '@/components/security/route-guard.tsx';
import Account from '@/pages/Account.tsx';
import Library from '@/pages/Library.tsx';
import Cosmetics from '@/pages/Cosmetics.tsx';
import ReviewPage from './pages/Review';

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <SecurityContextProvider>
        <WebSocketContextProvider>
          <LayoutContextProvider>
            <BrowserRouter>
              <Routes>
                <Route element={<Layout />}>
                  <Route path="/" element={<Home />} />
                  <Route path="/games" element={<Games />} />
                  <Route
                    path="/library"
                    element={
                      <RouteGuard>
                        <Library />
                      </RouteGuard>
                    }
                  />
                  <Route
                    path="/cosmetics"
                    element={
                      <RouteGuard>
                        <Cosmetics />
                      </RouteGuard>
                    }
                  />
                  <Route path="/games/:id" element={<GameDetail />} />
                  <Route
                    path="/games/:id/lobby"
                    element={
                      <RouteGuard>
                        <Lobby />
                      </RouteGuard>
                    }
                  />
                  <Route path="/profile/:id" element={<Profile />} />
                  <Route
                    path="/profile/settings"
                    element={
                      <RouteGuard>
                        <Settings />
                      </RouteGuard>
                    }
                  />
                  <Route
                    path="/account"
                    element={
                      <RouteGuard>
                        <Account />
                      </RouteGuard>
                    }
                  />
                  <Route path="/games/:id/play" element={<Play />} />
                  <Route
                    path="/games/:gameId/lobby/:lobbyId/review"
                    element={
                      <RouteGuard>
                        <ReviewPage />
                      </RouteGuard>
                    }
                  />
                </Route>
              </Routes>
            </BrowserRouter>
            <Toaster />
          </LayoutContextProvider>
        </WebSocketContextProvider>
      </SecurityContextProvider>
      <ReactQueryDevtools initialIsOpen={false} />
    </QueryClientProvider>
  );
}

export default App;
