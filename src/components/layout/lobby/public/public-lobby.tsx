import {
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import { useLobby } from '@/hooks/use-lobby.ts';
import { toast } from 'sonner';
import type { Game } from '@/model/game.ts';
import { LobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card.tsx';

import { Button } from '@/components/ui/button.tsx';
import { LoadingLobbyPlayerCard } from '@/components/layout/lobby/lobby-player-loading-card.tsx';
import { usePlayers } from '@/hooks/use-players.ts';

interface PrivateLobbyProps {
  game: Game;
  onClose: () => void; // pass dialog close handler
}

export function PublicLobby({ game, onClose }: PrivateLobbyProps) {
  const {
    isErrorAddingLobby,
    createLobbyError,
    lobby,
    isLoading: isLoadingLobby,
    leaveLobbyMutation,
    isError: hasLobbyError,
  } = useLobby();

  const { players, isError: hasPlayersError } = usePlayers(
    lobby?.playerIds ?? []
  );

  // Currently hardcoded to 2 players
  const player1 = players?.[0];
  const player2 = players?.[1];

  if (!lobby || isLoadingLobby) {
    return (
      <>
        <div className="">
          <DialogHeader>
            <DialogTitle>Public Lobby - {game.gameSpecs.title}</DialogTitle>
            <DialogDescription>
              Waiting for an opponent to join...
            </DialogDescription>
          </DialogHeader>
        </div>
      </>
    );
  }

  if (isErrorAddingLobby) {
    toast.error(`${createLobbyError?.response?.data.message}`);
  }

  // Handle lobby fetch errors
  if (hasLobbyError) {
    toast.error('Failed to load lobby');
  }

  // Handle player fetch errors
  if (hasPlayersError) {
    toast.error('Failed to load players');
  }

  // Handle lobby creation errors
  if (isErrorAddingLobby) {
    toast.error(
      createLobbyError?.response?.data.message || 'Failed to create lobby'
    );
  }

  return (
    <>
      <div className="">
        <DialogHeader>
          <DialogTitle>Public Lobby - {game.gameSpecs.title}</DialogTitle>
          <DialogDescription>
            Waiting for an opponent to join...
          </DialogDescription>
        </DialogHeader>

        <DialogDescription className="pb-5">
          <div className="flex items-center justify-center gap-8 py-8">
            <LobbyPlayerCard
              imageUrl="https://c.files.bbci.co.uk/017d/live/8703abf0-2180-11ef-9628-ff2abcc9602e.jpg"
              name={players && player1 ? player1.username : 'Loading...'}
            />
            <div className="text-4xl font-bold text-primary-foreground">VS</div>
            {players && player2 ? (
              <LobbyPlayerCard
                imageUrl="https://c.files.bbci.co.uk/017d/live/8703abf0-2180-11ef-9628-ff2abcc9602e.jpg"
                name={player2.username}
              />
            ) : (
              <LoadingLobbyPlayerCard />
            )}
          </div>
        </DialogDescription>
        <DialogFooter className="flex justify-between gap-2">
          <Button
            className="w-full"
            variant="destructive"
            onClick={() => {
              leaveLobbyMutation();
              onClose();
            }}
          >
            Leave Lobby
          </Button>
        </DialogFooter>
      </div>
    </>
  );
}
