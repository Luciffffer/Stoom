import { LayoutGridIcon, ListIcon } from 'lucide-react';
import { Button } from '@/components/ui/button.tsx';

interface LibraryToggleViewProps {
  view: 'grid' | 'list';
  setView: (view: 'grid' | 'list') => void;
}

export default function GameToggleView({
  view,
  setView,
}: LibraryToggleViewProps) {
  return (
    <div className="flex gap-1">
      <Button
        variant="ghost"
        className={`${view === 'grid' ? 'text-primary bg-accent' : ''} hover:text-primary transition duration-300`}
        onClick={() => setView('grid')}
      >
        <LayoutGridIcon className="w-4 h-4" />
      </Button>

      <Button
        variant="ghost"
        className={`${view === 'list' ? 'text-primary bg-accent' : ''} hover:text-primary transition duration-300`}
        onClick={() => setView('list')}
      >
        <ListIcon className="w-4 h-4" />
      </Button>
    </div>
  );
}
