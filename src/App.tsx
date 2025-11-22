import './App.css'
import axios from "axios"
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import {BrowserRouter, Routes} from "react-router-dom";



axios.defaults.baseURL = 'http://localhost:8080/api'
const queryClient = new QueryClient()


function App() {

    return (
        <QueryClientProvider client={queryClient}>
            <BrowserRouter>
                <Routes>
                    {/*<Route path="/match/:sessionId" element={}/>*/}
                </Routes>
            </BrowserRouter>
        </QueryClientProvider>
    )
}

export default App
