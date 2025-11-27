import {
    Dialog,
} from "@/components/ui/dialog.tsx"
import {ChooseLobby} from "@/components/layout/lobby/choose-lobby.tsx";

interface DialogDemoProps {
    open: boolean
    onOpenChange: (open: boolean) => void
    gameId: string
}

export function LobbyDialog({open, onOpenChange, gameId}: DialogDemoProps) {
    return (
        <Dialog open={open} onOpenChange={onOpenChange}>
            <ChooseLobby gameId={gameId}/>
        </Dialog>
    )
}
