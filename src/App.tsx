import Home from '@/pages/Home.tsx';
import SecurityContextProvider from '@/context/security/security-context-provider';
import { BrowserRouter, Routes, Route } from 'react-router';
import Games from './pages/Games';
import Layout from './components/layout/layout';
import { QueryClientProvider } from '@tanstack/react-query';
import { queryClient } from './lib/query-client';

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <SecurityContextProvider>
        <BrowserRouter>
          <Routes>
            <Route element={<Layout />}>
              <Route path="/" element={<Home />} />
              <Route path="/games" element={<Games />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </SecurityContextProvider>
    </QueryClientProvider>
  );
}

export default App;
