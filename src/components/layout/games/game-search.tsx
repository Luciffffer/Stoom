import { Button } from '@/components/ui/button';
import { Dialog, DialogContent, DialogTrigger } from '@/components/ui/dialog';
import { Input } from '@/components/ui/input';
import { useGameFilter } from '@/context/game-filter';
import { DialogTitle } from '@radix-ui/react-dialog';
import { Search } from 'lucide-react';
import { useEffect, useState, type FormEvent } from 'react';

// Doesn't look that great but I got a little constrained by Shadcn UI's Dialog component
// Maybe improve later

function GameSearch() {
  const { setSearchQuery, searchQuery } = useGameFilter();
  const [open, setOpen] = useState(false);
  const [value, setValue] = useState('');

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setValue(searchQuery);
  }, [searchQuery, open]);

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setSearchQuery(value);
    setOpen(false);
  };

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        <Button variant="ghost" size="icon-lg">
          <Search className="w-6! h-6!" />
        </Button>
      </DialogTrigger>
      <DialogContent aria-description="Search games menu">
        <DialogTitle className="text-lg font-bold">Search Games</DialogTitle>
        <form onSubmit={handleSubmit} className="flex gap-2 mt-2">
          <Input
            type="search"
            name="game-search"
            placeholder="Search games..."
            className="w-full h-full"
            value={value}
            onChange={e => setValue(e.target.value)}
            autoFocus
          />
          <Button size="icon-lg" type="submit">
            <Search className="w-5! h-5!" />
          </Button>
        </form>
      </DialogContent>
    </Dialog>
  );
}

export default GameSearch;
