import { Button } from '@/components/ui/button.tsx';
import {
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import { Bot, DoorOpen, LockIcon } from 'lucide-react';
import { useCreateLobby } from '@/hooks/use-lobby.ts';
import { toast } from 'sonner';
import { useNavigate } from 'react-router';

interface ChooseLobbyProps {
  gameId: string;
}

export function ChooseLobby({ gameId }: ChooseLobbyProps) {
  const {
    createLobbyMutation,
    isAddingLobby,
    isErrorAddingLobby,
    createLobbyError,
  } = useCreateLobby(gameId);

  const navigate = useNavigate();

  if (isErrorAddingLobby) {
    toast.error(`${createLobbyError?.response?.data.message}`);
  }

  return (
    <div>
      <DialogHeader>
        <DialogTitle>Play game</DialogTitle>
        <DialogDescription>
          Choose how you want to play the game
        </DialogDescription>
      </DialogHeader>
      <div className="flex gap-4 items-end justify-between w-full p-5">
        <Button
          className="flex-1 min-w-0 min-h-44"
          onClick={() => {
            createLobbyMutation({ gameId, type: 'PUBLIC' });
            navigate(`/games/${gameId}/lobby`);
          }}
          disabled={isAddingLobby}
        >
          <DoorOpen />
          <p className="text-base font-medium">Public</p>
        </Button>
        <Button
          className="flex-1 min-w-0 min-h-44"
          variant="outline"
          onClick={() => {
            createLobbyMutation({ gameId, type: 'PRIVATE' });
            navigate(`/games/${gameId}/lobby`);
          }}
          disabled={isAddingLobby}
        >
          <LockIcon />
          Private
        </Button>
        <Button
          className="flex-1 min-w-0 min-h-44"
          variant="outline"
          onClick={() => createLobbyMutation({ gameId, type: 'AI' })}
          disabled={isAddingLobby}
        >
          <Bot />
          AI
        </Button>
      </div>
    </div>
  );
}
