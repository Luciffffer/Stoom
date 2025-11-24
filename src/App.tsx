import './App.css'
import axios from "axios"
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import {BrowserRouter, Route, Routes} from "react-router-dom";
import MainLayout from "./components/layout/MainLayout.tsx";
import {MatchPage} from "./pages/MatchPage.tsx";



axios.defaults.baseURL = 'http://localhost:8080/api'
const queryClient = new QueryClient()


function App() {

    return (
        <QueryClientProvider client={queryClient}>
            <BrowserRouter>
                <Routes>
                    <Route path="/match/:sessionId" element={<MainLayout><MatchPage/></MainLayout>}/>
                </Routes>
            </BrowserRouter>
        </QueryClientProvider>
    )
}

export default App
