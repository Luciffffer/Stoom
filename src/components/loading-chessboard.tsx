import { useBoardSize } from '@/hooks/use-board-size';

function LoadingChessboard() {
  const { boardSize, containerRef } = useBoardSize();

  const delayPerSquare = 50;
  const pulseDuration = 1000;
  const totalCycleDuration = delayPerSquare * 64 + pulseDuration;

  return (
    <div
      className="flex-1 flex items-center justify-center w-full"
      ref={containerRef}
    >
      <div
        className="grid grid-cols-8 grid-rows-8 shadow-lg rounded-sm overflow-hidden animate-pulse"
        style={{ width: boardSize, height: boardSize }}
      >
        {Array.from({ length: 64 }).map((_, index) => {
          const isDark = Math.floor(index / 8) % 2 === (index % 8) % 2;
          return (
            <div
              key={index}
              className={`animate-pulse ${
                isDark ? 'bg-[#559A48]' : 'bg-[#DAEAD7]'
              }`}
              style={{
                animationDelay: `${index * delayPerSquare}ms`,
                animationDuration: `${totalCycleDuration}ms`,
                animationIterationCount: 'infinite',
                animationTimingFunction: 'ease-in-out',
              }}
            />
          );
        })}
      </div>
    </div>
  );
}

export default LoadingChessboard;
