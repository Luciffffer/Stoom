import { Button } from '@/components/ui/button';
import type { Game } from '@/model/game';
import { Play, WifiOff } from 'lucide-react';
import { PlayGameDialog } from '../lobby/play-game-dialog.tsx';
import { useContext, useState } from 'react';
import securityContext from '@/context/security/security-context';
import { RippleButton } from '@/components/ui/ripple-button.tsx';
import { useCreateLobby, useLobby } from '@/hooks/use-lobby.ts';
import { useNavigate } from 'react-router';

interface PlayButtonProps {
  game?: Game;
}

function PlayButton({ game }: PlayButtonProps) {
  const { isAuthenticated } = useContext(securityContext);

  const { lobby } = useLobby(game?.id, true);

  const { createLobbyMutation } = useCreateLobby(game!.id);

  const navigate = useNavigate();

  const [isPlayGameDialogOpen, setIsPlayGameDialogOpen] = useState(false);

  function handlePlayButtonClicked() {
    // If a lobby already exists, follow standard navigation
    if (lobby) {
      if (lobby.status === 'INGAME') {
        navigate(`/games/${game?.id}/play`);
        return;
      }
      navigate(`/games/${game?.id}/lobby`);
      return;
    }

    // If no lobby exists and it's a LOCAL game, auto-create a private lobby
    if (game?.multiplayerType === 'LOCAL') {
      createLobbyMutation(
        { gameId: game.id, type: 'PRIVATE' },
        {
          onSuccess: () => {
            navigate(`/games/${game.id}/lobby`);
          },
        }
      );
      return;
    }

    // Otherwise, open the lobby selection dialog for online games
    setIsPlayGameDialogOpen(true);
  }

  return (
    <>
      {game && game.online ? (
        <>
          <RippleButton
            className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto shrink"
            size="lg"
            onClick={handlePlayButtonClicked}
            disabled={!isAuthenticated()}
          >
            <Play className="w-4! h-4!" />
            Play
          </RippleButton>
          <PlayGameDialog
            open={isPlayGameDialogOpen}
            onOpenChange={setIsPlayGameDialogOpen}
            game={game}
          />
        </>
      ) : (
        <Button
          className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto
                  bg-muted"
          size="lg"
          disabled
        >
          <WifiOff />
          Game is offline
        </Button>
      )}
    </>
  );
}

export default PlayButton;
