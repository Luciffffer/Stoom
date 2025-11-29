import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { UserPlus, UserCheck } from 'lucide-react';
import { AnimatePresence, motion } from 'framer-motion';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';

export default function FriendButton() {
  const [status, setStatus] = useState<'not-friends' | 'requested' | 'friends'>(
    'not-friends'
  );

  const handleClick = () => {
    if (status === 'not-friends') {
      setStatus('requested');
    } else if (status === 'requested') {
      setStatus('friends');
    } else if (status === 'friends') {
      setStatus('not-friends');
    }
  };

  const variant = status === 'not-friends' ? 'default' : 'secondary';

  const tooltipText =
    status === 'requested'
      ? 'Click to cancel request'
      : status === 'friends'
        ? 'Remove friend'
        : null;

  return (
    <TooltipProvider disableHoverableContent={false}>
      <Tooltip>
        <TooltipTrigger asChild>
          <motion.div
            layout
            transition={{ duration: 0.25 }}
            className="inline-block"
          >
            <Button
              onClick={handleClick}
              variant={variant}
              className="relative overflow-hidden"
            >
              <AnimatePresence mode="wait" initial={false}>
                {status === 'not-friends' && (
                  <motion.div
                    key="not-friends"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -8 }}
                    transition={{ duration: 0.25 }}
                    className="flex items-center"
                  >
                    <UserPlus className="mr-2 h-4 w-4" />
                    Add Friend
                  </motion.div>
                )}

                {status === 'requested' && (
                  <motion.div
                    key="requested"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -8 }}
                    transition={{ duration: 0.25 }}
                    className="flex items-center"
                  >
                    <UserPlus className="mr-2 h-4 w-4" />
                    Request Sent
                  </motion.div>
                )}

                {status === 'friends' && (
                  <motion.div
                    key="friends"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -8 }}
                    transition={{ duration: 0.25 }}
                    className="flex items-center"
                  >
                    <UserCheck className="mr-2 h-4 w-4" />
                    Friends
                  </motion.div>
                )}
              </AnimatePresence>
            </Button>
          </motion.div>
        </TooltipTrigger>

        {tooltipText && (
          <TooltipContent side="bottom">{tooltipText}</TooltipContent>
        )}
      </Tooltip>
    </TooltipProvider>
  );
}
