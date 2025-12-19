import type { Game } from '@/model/game';
import { useContext, useEffect, useState } from 'react';
import securityContext from '@/context/security/security-context';
import { Button } from '@/components/ui/button.tsx';
import { cn } from '@/lib/utils.ts';
import { HeartHandshakeIcon, HeartIcon } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  useMarkAsFavourite,
  useUnmarkAsFavourite,
} from '@/hooks/favourite/use-favourite.ts';
import { toast } from 'sonner';
import { Spinner } from '@/components/ui/spinner.tsx';

interface FavouriteButtonProps {
  game?: Game;
}

function FavouriteButton({ game }: FavouriteButtonProps) {
  const { isAuthenticated, loggedInUser } = useContext(securityContext);

  const [isFavourite, setIsFavourite] = useState(!!game?.isFavourite);

  useEffect(() => {
    setIsFavourite(!!game?.isFavourite);
  }, [game]);

  const {
    mutate: markAsFavourite,
    isPending: isMarking,
    isError: markError,
  } = useMarkAsFavourite();
  const {
    mutate: unmarkAsFavourite,
    isPending: isUnmarking,
    isError: unmarkError,
  } = useUnmarkAsFavourite();

  const isLoading = isMarking || isUnmarking;

  const toggleFavourite = () => {
    if (!isAuthenticated() || !game || !loggedInUser?.id) return;

    if (!isFavourite) {
      markAsFavourite(
        { userId: loggedInUser.id, gameId: game.id },
        {
          onSuccess: () => setIsFavourite(true),
          onError: () => toast.error('Failed to mark favourite'),
        }
      );
    } else {
      unmarkAsFavourite(
        { userId: loggedInUser.id, gameId: game.id },
        {
          onSuccess: () => setIsFavourite(false),
          onError: () => toast.error('Failed to unmark favourite'),
        }
      );
    }

    console.log('isloading:', isLoading, 'isFavourite:', isFavourite);
  };

  return (
    <Button
      variant="outline"
      size="icon"
      onClick={() => toggleFavourite()}
      aria-label="Toggle favourite"
      className={cn(
        'relative h-12 w-12 transition-colors duration-300',
        isFavourite
          ? 'border-red-600 text-red-600 dark:border-red-400 dark:text-red-400' // ✅ keep red, no hover changes
          : 'border-gray-300 text-gray-700 hover:border-red-600 hover:text-red-600 dark:border-gray-600 dark:text-gray-300 dark:hover:border-red-400 dark:hover:text-red-400'
      )}
    >
      {/* Animate icon switching */}
      <AnimatePresence mode="wait">
        {isLoading ? (
          <motion.div
            key="loading"
            initial={{ scale: 0.8, opacity: 0 }}
            animate={{ scale: 1, opacity: 1 }}
            exit={{ scale: 0.8, opacity: 0 }}
            transition={{ duration: 0.5, ease: 'linear' }}
            className="absolute"
          >
            <Spinner />
          </motion.div>
        ) : isFavourite ? (
          <motion.div
            key="heart"
            initial={{ scale: 0.8, opacity: 0 }}
            animate={{ scale: 1, opacity: 1 }}
            exit={{ scale: 0.8, opacity: 0 }}
            transition={{ duration: 0.2 }}
            className="absolute"
          >
            <HeartHandshakeIcon className="w-5 h-5" />
          </motion.div>
        ) : (
          <motion.div
            key="heart-add"
            initial={{ scale: 0.8, opacity: 0 }}
            animate={{ scale: 1, opacity: 1 }}
            exit={{ scale: 0.8, opacity: 0 }}
            transition={{ duration: 0.2 }}
            className="absolute"
          >
            <HeartIcon className="w-4 h-4" />
          </motion.div>
        )}
      </AnimatePresence>
    </Button>
  );
}

export default FavouriteButton;
