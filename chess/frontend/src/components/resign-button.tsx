import { DoorOpen } from 'lucide-react';
import { Button } from './ui/button';
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from './ui/dialog';

interface ResignButtonProps {
  onResign: () => void;
}

function ResignButton({ onResign }: ResignButtonProps) {
  return (
    <Dialog>
      <DialogTrigger asChild>
        <Button variant="outline" size="lg">
          <DoorOpen />
          <span className="hidden md:block">Resign</span>
        </Button>
      </DialogTrigger>
      <DialogContent className="border-foreground/10 w-xs bg-muted **:text-center">
        <DialogHeader>
          <DialogTitle className="font-heading">Are you sure?</DialogTitle>
          <DialogDescription className="mt-2">
            Resigning will forfeit the game. This will result in a loss.
          </DialogDescription>
        </DialogHeader>
        <div className="flex justify-center gap-3 items-center mt-3">
          <DialogClose asChild>
            <Button variant="outline">Cancel</Button>
          </DialogClose>
          <Button variant="destructive" onClick={onResign}>
            Resign
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
}

export default ResignButton;
