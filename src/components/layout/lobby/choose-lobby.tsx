import {Button} from "@/components/ui/button.tsx"
import {
    DialogContent,
    DialogDescription,
    DialogHeader,
    DialogTitle
} from "@/components/ui/dialog.tsx"
import {Bot, DoorOpen, LockIcon} from "lucide-react";
import {addLobby} from "@/services/lobbyService.ts";

interface ChooseLobbyProps {
    gameId: string

}

export function ChooseLobby({gameId}: ChooseLobbyProps) {
    return (
        <form>
            <DialogContent>
                <DialogHeader>
                    <DialogTitle>Play game</DialogTitle>
                    <DialogDescription>
                        Choose how you want to play the game
                    </DialogDescription>
                </DialogHeader>
                <div className="flex gap-4 items-end justify-between w-full p-5">
                    <Button className="flex-1 min-w-0 min-h-44" onClick={() => addLobby(gameId, 'PUBLIC')}>
                        <DoorOpen/>
                        <p className="text-base font-medium">Public</p>
                    </Button>
                    <Button className="flex-1 min-w-0 min-h-44" variant="outline">
                        <LockIcon/>
                        Private
                    </Button>
                    <Button className="flex-1 min-w-0 min-h-44" variant="outline">
                        <Bot/>
                        AI
                    </Button>
                </div>
            </DialogContent>
        </form>
    )
}
