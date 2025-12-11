import { useEffect, useRef, useState } from 'react';

export function useBoardSize() {
  const [boardSize, setBoardSize] = useState(0);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const updateSize = () => {
      if (containerRef.current) {
        const availableWidth = containerRef.current.offsetWidth;
        const availableHeight = containerRef.current.offsetHeight;
        const size = Math.min(availableWidth, availableHeight);
        setBoardSize(size);
      }
    };

    updateSize();

    const resizeObserver = new ResizeObserver(updateSize);
    if (containerRef.current) {
      resizeObserver.observe(containerRef.current);
    }

    return () => {
      resizeObserver.disconnect();
    };
  }, []);

  return { boardSize, containerRef };
}