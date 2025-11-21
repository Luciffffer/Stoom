import {Bell, Users} from "lucide-react";
import UserMenu from "@/components/UserMenu.tsx";
import {Button} from "@/components/ui/button.tsx";

export default function Header() {
    const loggedIn = false;
    return (
        <div className="flex gap-6 ">
            <div className="flex gap-4 items-center">
                <h2 className="text-white font-bold pr-3">Stoom</h2>
                <h2 className="text-white">Home</h2>
                <h2 className="text-white">Games</h2>
                <h2 className="text-white">About</h2>
            </div>
            <div className="flex gap-6 ml-auto items-center">
                <Users className="text-white"/>
                <Bell className="text-white"/>


                {loggedIn ? (
                    <UserMenu/>
                ) : (
                    <Button className="bg-green-700 hover:bg-green-900 text-white">
                        Login
                    </Button>
                )}


            </div>
        </div>
    )
}