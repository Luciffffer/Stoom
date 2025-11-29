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

interface PrivateLobbyProps {
  game: Game;
  onClose: () => void; // pass dialog close handler
}

export function PrivateLobby({ game, onClose }: PrivateLobbyProps) {
  const { isErrorAddingLobby, createLobbyError, lobby, leaveLobbyMutation } =
    useLobby();

  if (isErrorAddingLobby) {
    toast.error(`${createLobbyError?.response?.data.message}`);
  }

  const handleCopyInvite = async () => {
    try {
      await navigator.clipboard.writeText(
        window.location.href + `?lobby=${lobby?.inviteCode}`
      );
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
              name="Mr Beast"
            />
            <div className="text-4xl font-bold text-primary-foreground">VS</div>
            <LoadingLobbyPlayerCard />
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
