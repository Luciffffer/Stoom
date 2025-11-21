import './App.css'
import Home from "@/pages/Home.tsx";
import SecurityContextProvider from "@/context/SecurityContextProvider.tsx";
import {BrowserRouter, Routes, Route} from "react-router";

function App() {

    return (
        <SecurityContextProvider>
            <BrowserRouter>
                <Routes>
                    <Route path="/" element={<Home/>}/>
                </Routes>
            </BrowserRouter>
        </SecurityContextProvider>
    )
}

export default App
