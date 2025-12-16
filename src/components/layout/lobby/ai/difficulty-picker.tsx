import { Label } from '@/components/ui/label';
import { RadioGroup, RadioGroupItem } from '@/components/ui/radio-group.tsx';
import type { AiBot } from '@/model/game.ts';
import { useId } from 'react';

interface Props {
  bots: AiBot[];
  selectedBotId: string;
  onBotChange: (botId: string) => void;
}

export function AiBotPicker({ bots, selectedBotId, onBotChange }: Props) {
  const id = useId();

  // Sort bots by displayOrder
  const sortedBots = [...bots].sort((a, b) => a.displayOrder - b.displayOrder);

  return (
    <RadioGroup
      className="grid grid-cols-1 sm:grid-cols-3 gap-4 w-full pb-6"
      value={selectedBotId}
      onValueChange={onBotChange}
    >
      <>
        {sortedBots.map(bot => (
          <div
            key={bot.id}
            className="relative flex w-full flex-col items-center gap-3 rounded-lg border-2 border-input p-6 shadow-sm cursor-pointer transition-all hover:border-primary/30 hover:shadow-md data-[state=checked]:border-primary data-[state=checked]:bg-primary/5"
          >
            <RadioGroupItem
              value={bot.id}
              id={`${id}-${bot.id}`}
              className="order-1 size-5 after:absolute after:inset-0 [&_svg]:size-3"
            />
            <div className="grid grow justify-items-center gap-2 text-center">
              <img
                src={bot.iconUrl}
                alt={bot.difficultyLevel}
                className="h-12 w-12 object-contain rounded-md"
              />
              <Label
                htmlFor={`${id}-${bot.id}`}
                className="text-s font-semibold cursor-pointer block w-full truncate text-center"
              >
                {bot.difficultyLevel}
              </Label>
            </div>
          </div>
        ))}
      </>
    </RadioGroup>
  );
}
