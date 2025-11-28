import {
    DialogContent,

} from "@/components/ui/dialog.tsx"
import {Dialog} from "@radix-ui/react-dialog";
import {ChooseLobby} from "@/components/layout/lobby/choose-lobby.tsx";
import {AILobby} from "@/components/layout/lobby/ai/ai-lobby.tsx";
import type {Game} from "@/model/game.ts";
import {useLobby} from "@/hooks/use-lobby.ts";
import {PrivateLobby} from "./private/private-lobby";

interface DialogDemoProps {
    open: boolean
    onOpenChange: (open: boolean) => void
    game: Game
}

export function LobbyDialog({open, onOpenChange, game}: DialogDemoProps) {
    const {lobby} = useLobby();

    return (
        <Dialog open={open} onOpenChange={onOpenChange}>
            <form>
                <DialogContent>
                    {!lobby && <ChooseLobby gameId={game.id}/>}
                    {lobby && lobby.type === "AI" && <AILobby game={game} onClose={() => onOpenChange(false)}/>}
                    {lobby && lobby.type === "PRIVATE" && <PrivateLobby game={game} onClose={() => onOpenChange(false)} />

                    }
                </DialogContent>


            </form>
        </Dialog>
    )
}
