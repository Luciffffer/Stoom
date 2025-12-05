import {
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import { useAddAiPlayer } from '@/hooks/use-lobby.ts';
import type { Game } from '@/model/game.ts';
import { useState } from 'react';
import { Button } from '@/components/ui/button.tsx';
import { DifficultyPicker } from '@/components/layout/lobby/ai/difficulty-picker.tsx';
import { useNavigate } from 'react-router';

interface AILobbyProps {
  game: Game;
}

export function AILobby({ game }: AILobbyProps) {
  const { addAiPlayerMutation } = useAddAiPlayer(game.id);

  const navigate = useNavigate();

  const [difficulty, setDifficulty] = useState<'easy' | 'normal' | 'hard'>(
    'easy'
  );

  return (
    <>
      <>
        <DialogHeader>
          <DialogTitle>Choose AI difficulty</DialogTitle>
          <DialogDescription className="pb-6">
            Select the difficulty level for your AI opponent
          </DialogDescription>
        </DialogHeader>

        <DialogDescription>
          <DifficultyPicker
            difficulty={difficulty}
            onDifficultyChange={value => setDifficulty(value)}
          />
        </DialogDescription>

        <DialogFooter>
          <Button
            className="w-full"
            onClick={() => {
              addAiPlayerMutation();
              navigate(`/games/${game.id}/lobby`);
            }}
          >
            Confirm difficulty
          </Button>
        </DialogFooter>
      </>
    </>
  );
}
