import './App.css'
import Home from "@/pages/Home.tsx";
import SecurityContextProvider from "@/context/SecurityContextProvider.tsx";

function App() {

    return (
        <SecurityContextProvider>
            <Home/>
        </SecurityContextProvider>
    )
}

export default App
