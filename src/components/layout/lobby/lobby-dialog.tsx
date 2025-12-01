import { DialogContent } from '@/components/ui/dialog.tsx';
import { Dialog } from '@radix-ui/react-dialog';
import { ChooseLobby } from '@/components/layout/lobby/choose-lobby.tsx';
import { AILobby } from '@/components/layout/lobby/ai/ai-lobby.tsx';
import type { Game } from '@/model/game.ts';
import { useLeaveLobby, useLobby } from '@/hooks/use-lobby.ts';
import { PrivateLobby } from './private/private-lobby';
import { PublicLobby } from '@/components/layout/lobby/public/public-lobby.tsx';
import { LobbySkeleton } from '@/components/layout/lobby/lobby-skeleton.tsx';
import { toast } from 'sonner';
import { Navigate } from 'react-router';

interface DialogDemoProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  game: Game;
}

export function LobbyDialog({ open, onOpenChange, game }: DialogDemoProps) {
  const { lobby, isLoading: isLobbyLoading, isError } = useLobby(open);

  const { leaveLobbyMutation } = useLeaveLobby();

  const handleClose = () => {
    if (lobby?.type === 'AI' && lobby?.status === 'PREGAME') {
      leaveLobbyMutation();
    }
    onOpenChange(false);
  };

  if (lobby?.status === 'INGAME' && lobby?.sessionId != null) {
    // redirect to play session
    return <Navigate to={`/games/${game.id}/play/${lobby.sessionId}`} />;
  }

  const renderLobby = () => {
    if (isError) toast.error('Error loading lobby');
    if (isLobbyLoading) return <LobbySkeleton />;
    if (!lobby) return <ChooseLobby gameId={game.id} />;

    switch (lobby.type) {
      case 'AI':
        return <AILobby game={game} />;
      case 'PRIVATE':
        return <PrivateLobby game={game} onClose={handleClose} />;
      case 'PUBLIC':
        return <PublicLobby game={game} onClose={handleClose} />;
      default:
        return null;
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
