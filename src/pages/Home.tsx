import Header from "@/components/Header.tsx";
import Hero from "@/components/Hero.tsx";

export default function Home() {
    return (
        <div className="flex flex-col">
            <Header/>
            <Hero/>
        </div>
    )
}