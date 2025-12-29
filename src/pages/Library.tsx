import { GameFilterProvider } from '@/context/game-filter';
import LibraryContent from '@/components/layout/library/library-content.tsx';

export default function Library() {
  return (
    <GameFilterProvider>
      <LibraryContent />
    </GameFilterProvider>
  );
}
