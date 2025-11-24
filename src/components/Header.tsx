import {Bell, Users} from "lucide-react";
import UserMenu from "@/components/UserMenu.tsx";
import {Button} from "@/components/ui/button.tsx";
import {useContext} from "react";
import SecurityContext from "@/context/SecurityContext.ts";

export default function Header() {
    const {isAuthenticated, login, isInitialised} = useContext(SecurityContext);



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


                {isAuthenticated() ? (
                    <UserMenu/>
                ) : (
                    <Button className="bg-green-700 hover:bg-green-900 text-white"     onClick={login}
                            disabled={!isInitialised}
                    >
                        Login
                    </Button>
                )}


            </div>
        </div>
    )
}