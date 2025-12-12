import {
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import { useAddAiPlayer } from '@/hooks/use-lobby.ts';
import type { Game } from '@/model/game.ts';
import { useState, useMemo } from 'react';
import { AiBotPicker } from '@/components/layout/lobby/ai/difficulty-picker.tsx';
import { useNavigate } from 'react-router';
import { toast } from 'sonner';
import { RippleButton } from '@/components/ui/ripple-button.tsx';

interface AILobbyProps {
  game: Game;
}

export function AILobby({ game }: AILobbyProps) {
  const { addAiPlayerMutation } = useAddAiPlayer(game.id);
  const navigate = useNavigate();

  // Sort bots by displayOrder and default to first one
  const sortedBots = useMemo(
    () =>
      [...game.supportedAiBots].sort((a, b) => a.displayOrder - b.displayOrder),
    [game.supportedAiBots]
  );

  const [selectedBotId, setSelectedBotId] = useState<string>(
    sortedBots[0]?.id ?? ''
  );

  const handleConfirmOpponent = () => {
    addAiPlayerMutation(selectedBotId, {
      onSuccess: () => navigate(`/games/${game.id}/lobby`),
      onError: () =>
        toast.error('Failed to add AI opponent. Please try again.'),
    });
  };

  return (
    <>
      <DialogHeader>
        <DialogTitle>Choose AI opponent</DialogTitle>
        <DialogDescription className="pb-6">
          Select the AI opponent for your game
        </DialogDescription>
      </DialogHeader>
      <DialogDescription>
        <AiBotPicker
          bots={game.supportedAiBots}
          selectedBotId={selectedBotId}
          onBotChange={setSelectedBotId}
        />
      </DialogDescription>
      <DialogFooter>
        <RippleButton className="w-full" onClick={handleConfirmOpponent}>
          Confirm opponent
        </RippleButton>
      </DialogFooter>
    </>
  );
}
