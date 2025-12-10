import { Button } from '@/components/ui/button';
import type { Game } from '@/model/game';
import { Play, WifiOff } from 'lucide-react';
import { LobbyDialog } from '../lobby/lobby-dialog';
import { useContext, useEffect, useState } from 'react';
import securityContext from '@/context/security/security-context';
import { useSearchParams } from 'react-router';
import { useJoinLobby } from '@/hooks/use-lobby';
import { toast } from 'sonner';
import { RippleButton } from '@/components/ui/ripple-button.tsx';

interface PlayButtonProps {
  game?: Game;
}

function PlayButton({ game }: PlayButtonProps) {
  const [searchParams] = useSearchParams();
  const { isAuthenticated } = useContext(securityContext);

  const { joinLobbyMutation, isErrorJoiningLobby, joinLobbyError } =
    useJoinLobby(game ? game.id : '');

  const lobbyCode = searchParams.get('lobby'); // Check for ?lobby=CODE
  const [isLobbyDialogOpen, setIsLobbyDialogOpen] = useState(false);

  if (isErrorJoiningLobby) {
    toast.error(`${joinLobbyError?.response?.data.message}`);
  }

  useEffect(
    () => {
      if (lobbyCode && isAuthenticated()) {
        console.log('Joining lobby with code:', lobbyCode);

        // Open the lobby dialog on the next tick to ensure proper rendering
        setTimeout(() => {
          joinLobbyMutation(lobbyCode);
          setIsLobbyDialogOpen(true);
        }, 0);
      }
    },
    [lobbyCode, isAuthenticated, joinLobbyMutation] // run effect if lobbyCode changes or auth status changes
  );

  function handlePlayButtonClicked() {
    setIsLobbyDialogOpen(true);
  }

  return (
    <>
      {game && game.online ? (
        <>
          <RippleButton
            className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto"
            size="lg"
            onClick={handlePlayButtonClicked}
            disabled={!isAuthenticated()}
          >
            <Play className="w-4! h-4!" />
            Play
          </RippleButton>
          <LobbyDialog
            open={isLobbyDialogOpen}
            onOpenChange={setIsLobbyDialogOpen}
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
