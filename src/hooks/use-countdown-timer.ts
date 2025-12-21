import { useEffect, useState } from "react";

interface UseCountdownTimerOptions {
  deadline: Date | null;
  onExpire?: () => void;
}

export function useCountdownTimer({ deadline, onExpire }: UseCountdownTimerOptions) {
  const [secondsLeft, setSecondsLeft] = useState<number | null>(null);

  useEffect(() => {
    if (!deadline) {
      setSecondsLeft(null);
      return;
    }

    const calculateSecondsLeft = () => {
      const now = new Date();
      const diff = deadline.getTime() - now.getTime();
      return Math.max(0, Math.floor(diff / 1000));
    };

    // Initial calculation
    setSecondsLeft(calculateSecondsLeft());

    // Update every second
    const interval = setInterval(() => {
      const remaining = calculateSecondsLeft();
      setSecondsLeft(remaining);

      if (remaining === 0 && onExpire) {
        onExpire();
      }
    }, 1000);

    return () => clearInterval(interval);
  }, [deadline, onExpire]);

  return secondsLeft;
}