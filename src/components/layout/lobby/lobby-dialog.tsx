import { DialogContent } from '@/components/ui/dialog.tsx';
import { Dialog } from '@radix-ui/react-dialog';
import { ChooseLobby } from '@/components/layout/lobby/choose-lobby.tsx';
import { AILobby } from '@/components/layout/lobby/ai/ai-lobby.tsx';
import type { Game } from '@/model/game.ts';
import { useLeaveLobby, useLobby } from '@/hooks/use-lobby.ts';
import { LobbySkeleton } from '@/components/layout/lobby/lobby-skeleton.tsx';
import { toast } from 'sonner';
import { Navigate } from 'react-router';

interface DialogDemoProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  game: Game;
}

export function LobbyDialog({ open, onOpenChange, game }: DialogDemoProps) {
  const { lobby, isLoading: isLobbyLoading, isError } = useLobby(game.id, open);

  const { leaveLobbyMutation } = useLeaveLobby(game.id);

  const handleClose = () => {
    if (lobby?.type === 'AI' && lobby?.status === 'PREGAME') {
      leaveLobbyMutation();
    }
    onOpenChange(false);
  };

  if (open && lobby?.status === 'INGAME' && lobby?.sessionId != null) {
    // redirect to play session
    return <Navigate to={`/games/${game.id}/play`} />;
  }

  // Only redirect to lobby page if not an AI lobby in PREGAME (still selecting difficulty)
  if (open && lobby && !(lobby.type === 'AI' && lobby.status === 'PREGAME')) {
    return <Navigate to={`/games/${game.id}/lobby`} />;
  }

  const renderLobby = () => {
    if (isError) toast.error('Error loading lobby');
    if (isLobbyLoading) return <LobbySkeleton />;
    if (!lobby) return <ChooseLobby gameId={game.id} />;

    if (lobby.type === 'AI') {
      return <AILobby game={game} />;
    }
  };

  return (
    <Dialog open={open} onOpenChange={isOpen => !isOpen && handleClose()}>
      <form>
        <DialogContent>{renderLobby()}</DialogContent>
      </form>
    </Dialog>
  );
}
