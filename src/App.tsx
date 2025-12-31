import axios from 'axios';
import { BrowserRouter, Route, Routes } from 'react-router';
import MatchPage from './pages/Match';
import { Toaster } from './components/ui/sonner';
import NotFoundPage from './pages/NotFound';

axios.defaults.baseURL = '/api/play/blitz-chess';

function App() {
  return (
    <>
      <BrowserRouter basename="/play/blitz-chess">
        <Routes>
          <Route path="/match/:ticket" element={<MatchPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </BrowserRouter>
      <Toaster />
    </>
  );
}

export default App;
