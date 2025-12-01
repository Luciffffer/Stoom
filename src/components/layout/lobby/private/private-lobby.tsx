import {
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import { useLeaveLobby, useLobby } from '@/hooks/use-lobby.ts';
import { toast } from 'sonner';
import type { Game } from '@/model/game.ts';
import { LobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card.tsx';
import { Button } from '@/components/ui/button.tsx';
import { LoadingLobbyPlayerCard } from '@/components/layout/lobby/lobby-player-loading-card.tsx';
import { usePlayers } from '@/hooks/use-players.ts';

interface PrivateLobbyProps {
  game: Game;
  onClose: () => void;
}

export function PrivateLobby({ game, onClose }: PrivateLobbyProps) {
  const { lobby } = useLobby();
  const { leaveLobbyMutation } = useLeaveLobby();
  const { players, isError: hasPlayersError } = usePlayers(
    lobby?.playerIds ?? []
  );

  // Currently hardcoded to 2 players
  const player1 = players?.[0];
  const player2 = players?.[1];

  // Handle player fetch errors
  if (hasPlayersError) {
    toast.error('Failed to load players');
  }

  const handleCopyInvite = async () => {
    if (!lobby?.inviteCode) return;

    try {
      const url = new URL(window.location.href);
      url.searchParams.set('lobby', lobby.inviteCode); // automatically adds or replaces the lobby param

      await navigator.clipboard.writeText(url.toString());
      toast.success('Invite copied to clipboard');
    } catch {
      toast.error('Failed to copy invite');
    }
  };

  return (
    <>
      <div className="">
        <DialogHeader>
          <DialogTitle>Private Lobby - {game.gameSpecs.title}</DialogTitle>
          <DialogDescription>
            Invite a friend to play together!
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
            variant="destructive"
            onClick={() => {
              onClose(); // close dialog immediately
              leaveLobbyMutation();
            }}
          >
            Leave Lobby
          </Button>
          <Button
            variant="outline"
            className="flex-1"
            onClick={handleCopyInvite}
          >
            Copy invite
          </Button>
        </DialogFooter>
      </div>
    </>
  );
}
