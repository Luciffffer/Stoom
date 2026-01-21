import { useCallback, useEffect, useRef, useState } from "react";

interface UseCountdownTimerOptions {
  deadline: Date | null;
  onExpire?: () => void;
}

export function useCountdownTimer({ deadline, onExpire }: UseCountdownTimerOptions) {
  const [, setTick] = useState(0);

  useEffect(() => {
    if (!deadline) return;

    const id = setInterval(() => {
      setTick(t => t + 1);
    }, 1000);

    return () => clearInterval(id);
  }, [deadline]);

  const secondsLeft = useCallback(() => {
    if (!deadline) return null;
    const now = Date.now();
    const diff = deadline.getTime() - now;
    return Math.max(0, Math.floor(diff / 1000));
  }, [deadline])();

  // call onExpire once when secondsLeft transitions to 0
  const expiredRef = useRef(false);
  useEffect(() => {
    if (secondsLeft === 0 && !expiredRef.current) {
      expiredRef.current = true;
      if (onExpire) onExpire();
    }
    if (secondsLeft === null || secondsLeft > 0) {
      expiredRef.current = false;
    }
  }, [secondsLeft, onExpire]);

  return secondsLeft;
}