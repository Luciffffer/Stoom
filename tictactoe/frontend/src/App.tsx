import './App.scss'
import axios from "axios"
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import {BrowserRouter, Route, Routes} from "react-router-dom";
import MainLayout from "./components/layout/MainLayout.tsx";
import {MatchPage} from "./pages/MatchPage.tsx";
import {Toaster} from "react-hot-toast";



axios.defaults.baseURL = '/api/play/tictactoe';
const queryClient = new QueryClient()


function App() {

    return (
        <QueryClientProvider client={queryClient}>
            <Toaster
                position="top-center"
                toastOptions={{
                    duration: 3000,
                    style: {
                        borderRadius: ".7rem",
                        background: "#404367",
                        padding: "1rem 1.2rem",
                        fontSize: "1.2rem",
                        color: "#fff",
                    },
                }}
            />


            <BrowserRouter basename='/play/tictactoe'>
                <Routes>
                    <Route path="/match/:sessionId" element={<MainLayout><MatchPage/></MainLayout>}/>
                </Routes>
            </BrowserRouter>
        </QueryClientProvider>
    )
}

export default App
