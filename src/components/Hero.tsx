import {Button} from "@/components/ui/button.tsx";

export default function Hero() {
    return (
        <div className="flex-1 items-center justify-center pt-40 flex flex-col">
            <h1 className="text-white text-5xl font-bold">Your Online Game Store</h1>
            <div className="w-1/4 text-center mt-16">
                <p className="text-gray-300">Stoom has been specially designed for you to play your favourite
                    board games with your friends
                    all in one place!</p>
            </div>

            <div className="flex gap-4 items-center mt-10">
                <Button className="bg-green-700 hover:bg-green-900 text-white">All games</Button>
                <Button className=" text-white">Sign up</Button>

            </div>
        </div>
    )
}