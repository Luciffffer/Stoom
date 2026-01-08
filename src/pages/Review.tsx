import ErrorState from '@/components/layout/play/error-state';
import { Skeleton } from '@/components/ui/skeleton';
import { useReview } from '@/hooks/use-review';
import { useEffect, useState } from 'react';
import { useParams } from 'react-router';

function ReviewPage() {
  const { gameId, lobbyId } = useParams();

  const data = useReview(gameId!, lobbyId!);

  const [iframeError, setIframeError] = useState(false);
  const [iframeKey, setIframeKey] = useState(0);

  useEffect(() => {
    if (!data.gameUrl) return;

    // eslint-disable-next-line react-hooks/set-state-in-effect
    setIframeError(false);
    fetch(data.gameUrl, { mode: 'no-cors' })
      .then(() => setIframeError(false))
      .catch(() => setIframeError(true));
  }, [data.gameUrl, iframeKey]);

  const handleRetry = () => {
    setIframeError(false);
    setIframeKey(prevKey => prevKey + 1);
  };

  return (
    <div className="px-6 flex">
      <div className="max-w-7xl w-full mx-auto gap-9 py-9 min-h-[calc(100vh-4.5rem)] lg:max-h-[calc(100vh-4.5rem)]">
        <section className="flex justify-center items-center h-full w-full bg-muted rounded-lg lg:min-h-full min-h-[calc(100vh-4.5rem)]">
          {data.isLoading || data.isError ? (
            <Skeleton className="w-full h-full" />
          ) : iframeError || !data.gameUrl ? (
            <ErrorState handleRetry={handleRetry} />
          ) : (
            <iframe
              key={iframeKey}
              src={data.gameUrl}
              title="Game Play"
              className="w-full h-full border-0 rounded-lg bg-muted"
              allow="fullscreen; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
              allowFullScreen
            />
          )}
        </section>
      </div>
    </div>
  );
}

export default ReviewPage;
